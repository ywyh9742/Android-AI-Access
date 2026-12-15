package dev.feiyu.faar
import android.content.Context
import org.json.JSONObject
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean

class BridgeServer private constructor(private val context:Context) {
 companion object {
  const val PORT=18766
  @Volatile private var instance:BridgeServer?=null
  @Synchronized fun start(context:Context) {
   if(instance?.running?.get()==true) return
   instance=BridgeServer(context.applicationContext).also { it.startInternal() }
  }
  @Synchronized fun stop() { instance?.stopInternal(); instance=null }
  fun isRunning()=instance?.running?.get()==true
 }
 private val running=AtomicBoolean(false)
 @Volatile private var server:ServerSocket?=null
 private fun startInternal() {
  if(!running.compareAndSet(false,true)) return
  Thread({
   try {
    val s=ServerSocket(); s.reuseAddress=true
    s.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"),PORT)); server=s
    while(running.get()) { val socket=s.accept(); Thread({ handle(socket) },"FAAR-Command-Client").start() }
   } catch(_:Exception) { running.set(false) }
  },"FAAR-Command-Bridge").start()
 }
 private fun handle(socket:Socket) {
  socket.use { c ->
   c.soTimeout=5000
   val reader=c.getInputStream().bufferedReader(Charsets.UTF_8)
   val writer=c.getOutputStream().bufferedWriter(Charsets.UTF_8)
   while(running.get()) {
    val line=try { reader.readLine() } catch(_:Exception) { null } ?: break
    val request=try { JSONObject(line) } catch(_:Exception) { JSONObject() }
    val response=if(line.length>8192) JSONObject().put("ok",false).put("error","request_too_large")
     else try { process(request) } catch(t:Throwable) { JSONObject().put("ok",false).put("error",t.message ?: "invalid_request") }
    response.put("requestId",request.optInt("requestId",0))
    writer.write(response.toString()); writer.newLine(); writer.flush()
   }
  }
 }
 private fun process(r:JSONObject):JSONObject {
  val supplied=r.optString("token")
  val expected=PairingStore.token(context)
  if(!MessageDigest.isEqual(supplied.toByteArray(),expected.toByteArray()))
   return JSONObject().put("ok",false).put("error","unauthorized")
  return when(r.optString("action")) {
   "status" -> JSONObject().put("ok",true).put("video",ProjectionService.isRunning)
    .put("accessibility",FaarAccessibilityService.active!=null).put("videoPort",18765).put("commandPort",PORT)
   "tap" -> {
    val x=r.optDouble("x",Double.NaN).toFloat(); val y=r.optDouble("y",Double.NaN).toFloat()
    if(!x.isFinite() || !y.isFinite() || x<0 || y<0) JSONObject().put("ok",false).put("error","invalid_coordinates")
    else { val ok=FaarAccessibilityService.performTap(x,y); JSONObject().put("ok",ok).put("action","tap") }
   }
   "swipe" -> {
    val x1=r.optDouble("x1",Double.NaN).toFloat(); val y1=r.optDouble("y1",Double.NaN).toFloat()
    val x2=r.optDouble("x2",Double.NaN).toFloat(); val y2=r.optDouble("y2",Double.NaN).toFloat()
    val d=r.optLong("durationMs",350).coerceIn(80,2000)
    if(listOf(x1,y1,x2,y2).any { !it.isFinite() || it<0 }) JSONObject().put("ok",false).put("error","invalid_coordinates")
    else { val ok=FaarAccessibilityService.performSwipe(x1,y1,x2,y2,d); JSONObject().put("ok",ok).put("action","swipe") }
   }
   else -> JSONObject().put("ok",false).put("error","unsupported_action")
  }
 }
 private fun stopInternal() { running.set(false); try { server?.close() } catch(_:Exception) {}; server=null }
}