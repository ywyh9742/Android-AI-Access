package dev.feiyu.faar

import java.security.MessageDigest
import java.security.PublicKey
import java.security.Signature
import java.util.Base64

/**
 * Verifies extension package identity before an installer or loader may
 * consider it. Verification does not grant Android permissions or load code.
 */
data class ExtensionManifest(
    val id: String,
    val version: String,
    val minFaarApi: String,
    val maxFaarApi: String,
    val artifactSha256: String,
    val signerId: String,
    val requestedCapabilities: List<String>,
    val signatureBase64: String
)

enum class ExtensionVerificationStatus { VERIFIED, REJECTED }

data class ExtensionVerificationResult(
    val status: ExtensionVerificationStatus,
    val reason: String,
    val artifactSha256: String? = null
)

class ExtensionTrustPolicy(
    private val runtimeApiVersion: String,
    trustedSigners: Map<String, PublicKey>,
    supportedCapabilityIds: Set<String>,
    private val maxArtifactBytes: Int = 25 * 1024 * 1024
) {
    // Defensive copies prevent callers from changing the trust roots or
    // capability allowlist after policy construction.
    private val trustedSigners = trustedSigners.toMap()
    private val supportedCapabilityIds = supportedCapabilityIds.toSet()
    init {
        require(isSemVer(runtimeApiVersion)) { "Runtime API version must be semantic version." }
        require(maxArtifactBytes in 1..100 * 1024 * 1024) { "Artifact size limit is invalid." }
    }

    fun verify(manifest: ExtensionManifest, artifact: ByteArray): ExtensionVerificationResult {
        fun reject(reason: String) = ExtensionVerificationResult(ExtensionVerificationStatus.REJECTED, reason)
        if (!manifest.id.matches(Regex("[a-z][a-z0-9]*(?:[.-][a-z0-9]+)*")) || manifest.id.length > 100)
            return reject("Invalid extension identifier.")
        if (!manifest.signerId.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")))
            return reject("Invalid signer identifier.")
        if (manifest.signatureBase64.isBlank() || manifest.signatureBase64.length > 2048)
            return reject("Manifest signature is missing or exceeds the size limit.")
        if (!isSemVer(manifest.version) || !isSemVer(manifest.minFaarApi) || !isSemVer(manifest.maxFaarApi))
            return reject("Extension and API versions must use semantic versioning.")
        if (compareVersions(manifest.minFaarApi, manifest.maxFaarApi) > 0)
            return reject("Declared FAAR API compatibility range is inverted.")
        if (compareVersions(runtimeApiVersion, manifest.minFaarApi) < 0 ||
            compareVersions(runtimeApiVersion, manifest.maxFaarApi) > 0)
            return reject("Extension is incompatible with this FAAR API version.")
        if (artifact.isEmpty() || artifact.size > maxArtifactBytes)
            return reject("Extension artifact is empty or exceeds the configured size limit.")
        if (manifest.requestedCapabilities.size > 64 ||
            manifest.requestedCapabilities.any { it.isBlank() || it.length > 120 } ||
            manifest.requestedCapabilities.size != manifest.requestedCapabilities.toSet().size)
            return reject("Requested capability declarations are invalid.")
        if (manifest.requestedCapabilities.any { it !in supportedCapabilityIds })
            return reject("Extension requests an unknown capability; manual compatibility review is required.")

        val actualHash = sha256(artifact)
        if (!manifest.artifactSha256.matches(Regex("[0-9a-fA-F]{64}")) ||
            !MessageDigest.isEqual(actualHash.lowercase().toByteArray(), manifest.artifactSha256.lowercase().toByteArray()))
            return reject("Extension artifact hash does not match its signed manifest.")

        val signer = trustedSigners[manifest.signerId] ?: return reject("Extension signer is not trusted.")
        if (!signer.algorithm.equals("RSA", ignoreCase = true)) return reject("Trusted signer key must use RSA.")
        val signatureBytes = try { Base64.getDecoder().decode(manifest.signatureBase64) }
            catch (_: IllegalArgumentException) { return reject("Manifest signature is not valid Base64.") }
        if (signatureBytes.isEmpty() || signatureBytes.size > 1024) return reject("Manifest signature size is invalid.")
        val validSignature = try {
            Signature.getInstance("SHA256withRSA").run {
                initVerify(signer)
                update(canonicalPayload(manifest).toByteArray(Charsets.UTF_8))
                verify(signatureBytes)
            }
        } catch (_: Exception) { false }
        if (!validSignature) return reject("Manifest signature verification failed.")

        return ExtensionVerificationResult(
            ExtensionVerificationStatus.VERIFIED,
            "Package identity, artifact hash, signer and FAAR API compatibility verified. Installation and execution remain separately gated.",
            actualHash
        )
    }

    companion object {
        fun canonicalPayload(manifest: ExtensionManifest): String = buildString {
            append("FAAR-EXTENSION-MANIFEST-V1\n")
            fun field(key: String, value: String) {
                append(key).append('=').append(value.length).append(':').append(value).append('\n')
            }
            field("id", manifest.id)
            field("version", manifest.version)
            field("minFaarApi", manifest.minFaarApi)
            field("maxFaarApi", manifest.maxFaarApi)
            field("artifactSha256", manifest.artifactSha256.lowercase())
            field("signerId", manifest.signerId)
            val capabilities = manifest.requestedCapabilities.sorted()
            field("capabilityCount", capabilities.size.toString())
            capabilities.forEach { field("capability", it) }
        }

        fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
            .digest(bytes).joinToString("") { "%02x".format(it) }

        private data class SemVer(
            val major: String,
            val minor: String,
            val patch: String,
            val prerelease: List<String>,
            val build: List<String>
        )

        private fun parseSemVer(value: String): SemVer? {
            if (value.length > 256) return null
            val match = Regex("^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?(?:\\+([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?$")
                .matchEntire(value) ?: return null
            val prerelease = match.groupValues[4].takeIf { it.isNotEmpty() }?.split('.') ?: emptyList()
            if (prerelease.any { isNumericIdentifier(it) && it.length > 1 && it[0] == '0' }) return null
            return SemVer(
                match.groupValues[1], match.groupValues[2], match.groupValues[3],
                prerelease, match.groupValues[5].takeIf { it.isNotEmpty() }?.split('.') ?: emptyList()
            )
        }

        private fun isSemVer(value: String): Boolean = parseSemVer(value) != null

        private fun isNumericIdentifier(value: String): Boolean =
            value.isNotEmpty() && value.all { it in '0'..'9' }

        private fun compareNumericIdentifiers(left: String, right: String): Int =
            when {
                left.length != right.length -> left.length.compareTo(right.length)
                else -> left.compareTo(right)
            }

        private fun compareVersions(left: String, right: String): Int {
            val a = requireNotNull(parseSemVer(left))
            val b = requireNotNull(parseSemVer(right))
            for ((x, y) in listOf(a.major to b.major, a.minor to b.minor, a.patch to b.patch)) {
                val compared = compareNumericIdentifiers(x, y)
                if (compared != 0) return compared
            }
            if (a.prerelease.isEmpty() && b.prerelease.isNotEmpty()) return 1
            if (a.prerelease.isNotEmpty() && b.prerelease.isEmpty()) return -1
            for (index in 0 until minOf(a.prerelease.size, b.prerelease.size)) {
                val x = a.prerelease[index]
                val y = b.prerelease[index]
                val xNumeric = isNumericIdentifier(x)
                val yNumeric = isNumericIdentifier(y)
                val compared = when {
                    xNumeric && yNumeric -> compareNumericIdentifiers(x, y)
                    xNumeric -> -1
                    yNumeric -> 1
                    else -> x.compareTo(y)
                }
                if (compared != 0) return compared
            }
            return a.prerelease.size.compareTo(b.prerelease.size)
        }
    }
}
