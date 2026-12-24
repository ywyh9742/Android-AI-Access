#!/usr/bin/env bash
set -uo pipefail
cd /work
echo "Native build architecture: $(uname -m)"
java -version

python_status=0
(cd tools/android-analysis/androguard-mcp-bridge && python3 -m unittest -v test_server) > /work/CI-PYTHON-TESTS.log 2>&1 || python_status=$?
cat /work/CI-PYTHON-TESTS.log

cd development/android
chmod +x gradlew
gradle_status=0
./gradlew --no-daemon --build-cache --continue --stacktrace \
  :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug :app:assembleDebug \
  > /work/CI-GRADLE-VALIDATION.log 2>&1 || gradle_status=$?
cat /work/CI-GRADLE-VALIDATION.log

PYTHON_STATUS="$python_status" GRADLE_STATUS="$gradle_status" python3 - <<'PY'
from pathlib import Path
import os, re, xml.etree.ElementTree as ET

root = Path("/work/development/android/app/build")
lines = [
    "ANDROID-AI-ACCESS CI DIAGNOSTICS",
    "===============================",
    f"Python bridge exit status: {os.environ['PYTHON_STATUS']}",
    f"Gradle validation exit status: {os.environ['GRADLE_STATUS']}",
    "",
]
def add(title, items):
    lines.extend([title, "-" * len(title)])
    lines.extend(items or ["None detected."])
    lines.append("")

junit_files = sorted((root / "test-results").rglob("TEST-*.xml"))
total = failures = errors = skipped = 0
junit_issues = []
for path in junit_files:
    try:
        suite = ET.parse(path).getroot()
    except Exception as exc:
        junit_issues.append(f"UNREADABLE XML {path}: {exc}")
        continue
    suites = [suite] if suite.tag == "testsuite" else list(suite.iter("testsuite"))
    for node in suites:
        total += int(node.attrib.get("tests", 0) or 0)
        failures += int(node.attrib.get("failures", 0) or 0)
        errors += int(node.attrib.get("errors", 0) or 0)
        skipped += int(node.attrib.get("skipped", 0) or 0)
        for case in node.findall(".//testcase"):
            for kind in ("failure", "error"):
                issue = case.find(kind)
                if issue is not None:
                    detail = " ".join((issue.text or "").split())
                    junit_issues.append(
                        f"[{kind.upper()}] {case.attrib.get('classname','?')} :: {case.attrib.get('name','?')}\n"
                        f"  message: {issue.attrib.get('message','')}\n  detail: {detail[:5000]}"
                    )
lines.extend([f"JUnit files: {len(junit_files)}",
              f"JUnit totals: tests={total}, failures={failures}, errors={errors}, skipped={skipped}", ""])
add("ALL JUNIT FAILURE / ERROR DETAILS", junit_issues)

lint_files = sorted((root / "reports").glob("lint-results*.xml"))
lint_issues = []
for path in lint_files:
    try:
        tree = ET.parse(path)
    except Exception as exc:
        lint_issues.append(f"UNREADABLE LINT XML {path}: {exc}")
        continue
    for issue in tree.getroot().iter("issue"):
        loc = issue.find("location")
        where = "" if loc is None else f"{loc.attrib.get('file','')}:{loc.attrib.get('line','?')}"
        lint_issues.append(f"[{issue.attrib.get('severity','?')}] {issue.attrib.get('id','?')} {where}\n  {issue.attrib.get('message','')}")
add("ALL ANDROID LINT ISSUES", lint_issues)

p = Path("/work/CI-PYTHON-TESTS.log")
pylog = p.read_text(errors="replace").splitlines() if p.exists() else []
pyhits = [x for x in pylog if re.search(r"(^FAIL:|^ERROR:|^FAILED|^Ran \d+ tests?.*FAILED|Traceback \(most recent call last\))", x)]
add("PYTHON BRIDGE FAILURE MARKERS", pyhits)

p = Path("/work/CI-GRADLE-VALIDATION.log")
glog = p.read_text(errors="replace").splitlines() if p.exists() else []
pattern = re.compile(r"FAILURE: Build failed|Execution failed for task|What went wrong:|Could not (resolve|find|download)|Could not GET|HTTP 4\d\d|^e: |error:|BUILD FAILED|FAILED$|> Task .* FAILED", re.I)
ghits = []
for i, line in enumerate(glog):
    if pattern.search(line):
        block = "\n".join(glog[max(0,i-2):min(len(glog),i+7)]).strip()
        if block and block not in ghits:
            ghits.append(block)
add("GRADLE / COMPILATION / DEPENDENCY DIAGNOSTICS", ghits)
tasks = [x for x in glog if re.match(r"> Task .* (FAILED|UP-TO-DATE|FROM-CACHE|SKIPPED)$", x)]
add("GRADLE TASK OUTCOMES", tasks)

# Distinguish a clean report from a stage that never ran because an upstream
# compilation/dependency task failed. Missing reports are not "zero issues".
not_run = []
if not junit_files:
    not_run.append("JVM unit-test results unavailable: no JUnit XML was produced; inspect Gradle task outcomes and the first upstream failure.")
if not lint_files:
    not_run.append("Android Lint results unavailable: no lint XML was produced; lint may not have started because an upstream task failed.")
if not_run:
    add("VALIDATION STAGES WITHOUT REPORTS", not_run)
if not junit_files: lines.append("WARNING: No JUnit XML files were found; this is not evidence that tests passed.")
if not lint_files: lines.append("WARNING: No Android Lint XML report was found; this is not evidence that lint passed.")
if not any((junit_issues, lint_issues, pyhits, ghits)):
    lines.append("No structured failure details detected; inspect full HTML reports and logs.")
Path("/work/CI-DIAGNOSTICS.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")
print("\n".join(lines))
PY
if [ "$python_status" -ne 0 ]; then exit "$python_status"; fi
exit "$gradle_status"
