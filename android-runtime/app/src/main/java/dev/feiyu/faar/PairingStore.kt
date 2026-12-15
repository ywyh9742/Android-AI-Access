package dev.feiyu.faar
import android.content.Context
import java.security.SecureRandom
object PairingStore {
 private const val PREFS="faar_pairing"
 private const val KEY="local_pairing_token"
 fun token(context:Context):String {
  val p=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
  p.getString(KEY,null)?.let { if(it.isNotBlank()) return it }
  val b=ByteArray(24); SecureRandom().nextBytes(b)
  val value=b.joinToString("") { "%02x".format(it) }
  p.edit().putString(KEY,value).apply()
  return value
 }
}