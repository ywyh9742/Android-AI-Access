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
    private val trustedSigners: Map<String, PublicKey>,
    private val supportedCapabilityIds: Set<String>,
    private val maxArtifactBytes: Int = 25 * 1024 * 1024
) {
    init {
        require(isSemVer(runtimeApiVersion)) { "Runtime API version must be semantic version." }
        require(maxArtifactBytes in 1..100 * 1024 * 1024) { "Artifact size limit is invalid." }
    }

    fun verify(manifest: ExtensionManifest, artifact: ByteArray): ExtensionVerificationResult {
        fun reject(reason: String) = ExtensionVerificationResult(ExtensionVerificationStatus.REJECTED, reason)
        if (!manifest.id.matches(Regex("[a-z][a-z0-9]*(?:[.-][a-z0-9]+)*")) || manifest.id.length > 100)
            return reject("Invalid extension identifier.")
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
        val signatureBytes = try { Base64.getDecoder().decode(manifest.signatureBase64) }
            catch (_: IllegalArgumentException) { return reject("Manifest signature is not valid Base64.") }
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

        private fun isSemVer(value: String): Boolean =
            value.matches(Regex("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:-[0-9A-Za-z.-]+)?"))

        private fun compareVersions(left: String, right: String): Int {
            val a = left.substringBefore('-').split('.').map { it.toInt() }
            val b = right.substringBefore('-').split('.').map { it.toInt() }
            for (index in 0..2) {
                val compared = a[index].compareTo(b[index])
                if (compared != 0) return compared
            }
            val aPre = left.substringAfter('-', "")
            val bPre = right.substringAfter('-', "")
            return when {
                aPre.isEmpty() && bPre.isNotEmpty() -> 1
                aPre.isNotEmpty() && bPre.isEmpty() -> -1
                else -> aPre.compareTo(bPre)
            }
        }
    }
}
