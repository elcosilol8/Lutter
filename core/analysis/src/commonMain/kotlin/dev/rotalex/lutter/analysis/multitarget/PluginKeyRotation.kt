package dev.rotalex.lutter.analysis.multitarget

/**
 * Key rotation record linking an old key to its replacement.
 */
public data class KeyRotation(
    val publisher: String,
    val oldKeyId: String,
    val newKeyId: String,
    val rotatedAtMillis: Long,
    val signatureByOldKey: String,
    val signatureByNewKey: String,
) {
    /**
     * Payload both keys sign to authorize the rotation.
     */
    public fun payload(): String = rotationPayload(publisher, oldKeyId, newKeyId, rotatedAtMillis)
}

/**
 * Canonical rotation payload.
 */
public fun rotationPayload(
    publisher: String,
    oldKeyId: String,
    newKeyId: String,
    atMillis: Long,
): String = "rotate\n" + publisher + "\n" + oldKeyId + "\n" + newKeyId + "\n" + atMillis

/**
 * Creates a rotation signed by both the old and the new key.
 */
public fun createKeyRotation(
    publisher: String,
    oldKey: SigningKey,
    newKey: SigningKey,
    atMillis: Long,
): KeyRotation {
    val payload = rotationPayload(publisher, oldKey.keyId, newKey.keyId, atMillis)
    return KeyRotation(
        publisher = publisher,
        oldKeyId = oldKey.keyId,
        newKeyId = newKey.keyId,
        rotatedAtMillis = atMillis,
        signatureByOldKey = oldKey.sign(payload),
        signatureByNewKey = newKey.sign(payload),
    )
}

/**
 * Verifies a rotation against both secrets.
 */
public fun verifyKeyRotation(
    rotation: KeyRotation,
    oldSecret: String,
    newSecret: String,
): Boolean =
    verifySignature(oldSecret, rotation.payload(), rotation.signatureByOldKey) &&
        verifySignature(newSecret, rotation.payload(), rotation.signatureByNewKey)

/**
 * Applies a verified rotation to a trust store, preserving trust level.
 */
public fun TrustStore.applyRotation(
    rotation: KeyRotation,
    newKey: SigningKey,
    oldSecret: String,
): Boolean {
    val record = publisher(rotation.publisher) ?: return false
    if (record.keyId != rotation.oldKeyId) return false
    if (!verifyKeyRotation(rotation, oldSecret, newKey.secret)) return false
    registerPublisher(rotation.publisher, record.level, newKey)
    revoke(
        Revocation(
            subject = rotation.oldKeyId,
            reason = "rotated to " + rotation.newKeyId,
            revokedAtMillis = rotation.rotatedAtMillis,
        ),
    )
    return true
}

/**
 * Trust chain link: one publisher vouching for another.
 */
public data class TrustVouch(
    val voucher: String,
    val subject: String,
    val level: TrustLevel,
    val signature: String,
) {
    /**
     * Payload the voucher signs.
     */
    public fun payload(): String = "vouch\n" + voucher + "\n" + subject + "\n" + level.name
}

/**
 * Creates a vouch signed by the voucher key.
 */
public fun createVouch(
    voucher: String,
    subject: String,
    level: TrustLevel,
    key: SigningKey,
): TrustVouch {
    val unsigned = TrustVouch(voucher, subject, level, "")
    return unsigned.copy(signature = key.sign(unsigned.payload()))
}

/**
 * Effective trust from vouches, capped one level below the best voucher.
 *
 * A publisher can never raise another above its own level minus one, and
 * untrusted vouchers contribute nothing.
 */
public fun vouchedTrustLevel(
    subject: String,
    vouches: List<TrustVouch>,
    trustStore: TrustStore,
): TrustLevel {
    var best = TrustLevel.UNTRUSTED
    for (vouch in vouches.filter { it.subject == subject }) {
        val voucherLevel = trustStore.levelOf(vouch.voucher)
        if (voucherLevel == TrustLevel.UNTRUSTED) continue
        val secret = trustStore.secretFor(trustStore.publisher(vouch.voucher)?.keyId ?: "") ?: continue
        if (!verifySignature(secret, vouch.payload(), vouch.signature)) continue
        val cap = TrustLevel.entries[maxOf(0, voucherLevel.ordinal - 1)]
        val granted = if (vouch.level.ordinal <= cap.ordinal) vouch.level else cap
        if (granted.ordinal > best.ordinal) best = granted
    }
    return best
}
