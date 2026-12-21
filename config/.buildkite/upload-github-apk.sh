#!/usr/bin/env bash
set -euo pipefail
REPO=ywyh9742/Android-AI-Access
BRANCH="$BUILDKITE_BRANCH"
API=https://api.github.com
APK_REL=development/android/app/build/outputs/apk/debug/app-debug.apk
TOKEN="$(buildkite-agent secret get ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN)"
[[ -n "$TOKEN" ]]
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
AUTH=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
upload_file() {
  local src="$1" path="$2" msg="$3" old="$TMP/old.json" body="$TMP/body.json" out="$TMP/out.json" status sha
  python3 -c 'import base64,json,sys; p,o,m,b=sys.argv[1:]; json.dump({"message":m,"content":base64.b64encode(open(p,"rb").read()).decode(),"branch":b},open(o,"w"))' "$src" "$body" "$msg" "$BRANCH"
  status="$(curl -sS -o "$old" -w '%{http_code}' "$API/repos/$REPO/contents/$path?ref=$BRANCH" "\${AUTH[@]}")"
  if [[ "$status" == 200 ]]; then
    sha="$(python3 -c 'import json,sys;print(json.load(open(sys.argv[1]))["sha"])' "$old")"
    python3 -c 'import json,sys; p,s=sys.argv[1:]; d=json.load(open(p));d["sha"]=s;json.dump(d,open(p,"w"))' "$body" "$sha"
  elif [[ "$status" != 404 ]]; then cat "$old" >&2; return 1; fi
  status="$(curl -sS -o "$out" -w '%{http_code}' -X PUT "$API/repos/$REPO/contents/$path" "\${AUTH[@]}" -H 'Content-Type: application/json' --data-binary "@$body")"
  [[ "$status" == 200 || "$status" == 201 ]] || { cat "$out" >&2; return 1; }
  python3 -c 'import json,sys;print(json.load(open(sys.argv[1]))["content"]["sha"])' "$out"
}
archive_apk() {
  local file="$1" n="$2" ver="$3" code="$4" commit="$5" src="$6"
  [[ -s "$file" ]] || return 0
  local name="Build-$(printf '%03d' "$n")-app-debug.apk" path="insurance/Build-$(printf '%03d' "$n")-app-debug.apk"
  local digest size blob manifest
  digest="$(sha256sum "$file" | cut -d ' ' -f1)"
  size="$(stat -c '%s' "$file")"
  blob="$(upload_file "$file" "$path" "archive Buildkite APK #$n [skip ci]")"
  manifest="$TMP/manifest-$n.json"
  python3 -c 'import json,sys; o,n,name,path,size,digest,blob,ver,code,commit,branch,src=sys.argv[1:]; d={"archive":"Build #"+n,"repository":"ywyh9742/Android-AI-Access","source":{"provider":src,"build_number":int(n),"branch":branch,"commit":commit,"app_version":ver,"version_code":int(code)},"file":{"filename":name,"repository_path":path,"size_bytes":int(size),"sha256":digest,"git_blob_sha":blob,"raw_download_url":"https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/"+branch+"/"+path},"verification":{"apk_archived":True,"sha256_recalculated":True}};json.dump(d,open(o,"w"),ensure_ascii=False,indent=2)' "$manifest" "$n" "$name" "$path" "$size" "$digest" "$blob" "$ver" "$code" "$commit" "$BRANCH" "$src"
  upload_file "$manifest" "insurance/Build-$(printf '%03d' "$n")-manifest.json" "archive APK manifest #$n [skip ci]" >/dev/null
  echo "Archived #$n: $path ($size bytes, SHA256 $digest)"
}
for n in 70 109; do
  dest="$TMP/old-$n"; mkdir -p "$dest"
  if buildkite-agent artifact download "$APK_REL" "$dest" --build "$n" --step android-validation >/dev/null 2>&1; then
    f="$(find "$dest" -type f -name app-debug.apk -print -quit)"
    if [[ -n "$f" ]]; then
      if [[ "$n" == 70 ]]; then archive_apk "$f" 70 0.2.2 4 4a4cfb64fa94c14370eaf2f86310b421a2534f58 Buildkite
      else archive_apk "$f" 109 0.2.3 6 fcc2fe1d29ff1cdb84dacadea8fc49b075702aac Buildkite; fi
    else echo "WARNING: #$n artifact had no APK." >&2; fi
  else echo "WARNING: #$n artifact unavailable; backfill pending." >&2; fi
done
rel="$TMP/release.json"
rs="$(curl -sS -o "$rel" -w '%{http_code}' "$API/repos/$REPO/releases/tags/v0.2.3-test" "\${AUTH[@]}")"
if [[ "$rs" == 200 ]]; then
  rid="$(python3 -c 'import json,sys;print(json.load(open(sys.argv[1]))["id"])' "$rel")"
  curl -fsS "$API/repos/$REPO/releases/$rid/assets?per_page=100" "\${AUTH[@]}" -o "$TMP/assets.json"
  url="$(python3 -c 'import json,sys; a=json.load(open(sys.argv[1]));print(next((x["browser_download_url"] for x in a if x["name"]=="Android-AI-Access-0.2.3-test.apk"),""))' "$TMP/assets.json")"
  [[ -n "$url" ]] || { echo "Expected Build #119 APK missing; refusing to delete Release." >&2; exit 1; }
  curl -fsSL "\${AUTH[@]}" "$url" -o "$TMP/Build-119.apk"
  archive_apk "$TMP/Build-119.apk" 119 0.2.3 6 0299220963d710fb89ea4da7b80ded75fab841b5 "GitHub Release asset"
  ds="$(curl -sS -o "$TMP/del.json" -w '%{http_code}' -X DELETE "$API/repos/$REPO/releases/$rid" "\${AUTH[@]}")"
  [[ "$ds" == 204 || "$ds" == 404 ]] || { cat "$TMP/del.json" >&2; exit 1; }
  ts="$(curl -sS -o "$TMP/tag.json" -w '%{http_code}' -X DELETE "$API/repos/$REPO/git/refs/tags/v0.2.3-test" "\${AUTH[@]}")"
  [[ "$ts" == 204 || "$ts" == 404 ]] || { cat "$TMP/tag.json" >&2; exit 1; }
  echo "Deleted erroneous Release and tag v0.2.3-test after archiving Build #119."
elif [[ "$rs" == 404 ]]; then echo "Erroneous Release already absent."
else cat "$rel" >&2; exit 1; fi
ver="$(sed -n 's/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"\([^"]*\)".*/\1/p' development/android/app/build.gradle.kts | head -n1)"
code="$(sed -n 's/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*\([0-9][0-9]*\).*/\1/p' development/android/app/build.gradle.kts | head -n1)"
archive_apk "$APK_REL" "$BUILDKITE_BUILD_NUMBER" "$ver" "$code" "$BUILDKITE_COMMIT" Buildkite
echo "APK repository archiving completed."
