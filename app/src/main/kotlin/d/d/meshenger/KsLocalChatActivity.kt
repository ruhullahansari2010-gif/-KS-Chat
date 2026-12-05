/* SPDX-License-Identifier: GPL-3.0-or-later */
package d.d.meshenger

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.*
import java.net.*
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import org.json.JSONObject

class KsLocalChatActivity : Activity() {
    private val port=18762
    private val worker=Executors.newSingleThreadExecutor()
    private val peers=ConcurrentHashMap<String,Peer>()
    private data class Peer(val name:String,val ip:InetAddress,val time:Long)
    @Volatile private var socket:DatagramSocket?=null
    @Volatile private var active=false
    @Volatile private var generation=0
    @Volatile private var selected:String?=null
    private lateinit var root:LinearLayout
    private lateinit var content:LinearLayout
    private lateinit var prefs:android.content.SharedPreferences
    private lateinit var uid:String
    @Volatile private var nick="KS Chat"
    private val bg=0xff061820.toInt(); private val panel=0xff0b3039.toInt(); private val cyan=0xff36e9e7.toInt(); private val white=0xffefffff.toInt()
    private val logs=HashMap<String,MutableList<String>>()
    private fun tr(fa:String,en:String)=if(KsLanguage.get(this)=="en") en else fa
    private fun dp(x:Int)=(x*resources.displayMetrics.density+0.5f).toInt()
    private fun rounded(c:Int, radius:Int=16)=GradientDrawable().apply{setColor(c);cornerRadius=dp(radius).toFloat();setStroke(dp(1),0xff16717a.toInt())}
    private fun label(s:String,size:Float=16f)=TextView(this).apply{text=s;textSize=size;setTextColor(white);setPadding(dp(12),dp(10),dp(12),dp(10))}
    private fun button(s:String, f:()->Unit)=label(s).apply{gravity=Gravity.CENTER;background=rounded(panel);isClickable=true;setOnClickListener{f()}}
    private fun stack()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
    private fun add(v:View){content.addView(v,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(8)})}
    override fun onCreate(b:Bundle?){super.onCreate(b);prefs=getSharedPreferences("ks_local_chat",MODE_PRIVATE);uid=prefs.getString("id",null)?:UUID.randomUUID().toString().also{prefs.edit().putString("id",it).apply()};nick=prefs.getString("name","KS Chat")?:"KS Chat";window.statusBarColor=bg;window.navigationBarColor=bg;render()}
    override fun onStart(){super.onStart();startNetwork()}
    override fun onStop(){active=false;generation++;socket?.close();socket=null;super.onStop()}
    override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
    private fun packet(type:String,text:String="",to:String="")=JSONObject().put("ks",1).put("type",type).put("id",uid).put("name",nick).put("text",text).put("to",to).toString().toByteArray(Charsets.UTF_8)
    private fun emit(s:DatagramSocket,bytes:ByteArray,ip:InetAddress){s.send(DatagramPacket(bytes,bytes.size,ip,port))}
    private fun announce(s:DatagramSocket){val bytes=packet("hello");val targets=HashSet<InetAddress>();targets.add(InetAddress.getByName("255.255.255.255"));try{val ifs=NetworkInterface.getNetworkInterfaces();while(ifs!=null&&ifs.hasMoreElements()){val i=ifs.nextElement();if(i.isUp&&!i.isLoopback)for(x in i.interfaceAddresses)x.broadcast?.let{targets.add(it)}}}catch(_:Exception){};for(ip in targets)try{emit(s,bytes,ip)}catch(_:Exception){}}
    private fun startNetwork(){if(active)return;active=true;val g=++generation;Thread{var s:DatagramSocket?=null;try{val local=DatagramSocket(null);s=local;local.reuseAddress=true;local.broadcast=true;local.bind(InetSocketAddress(port));local.soTimeout=700;if(!active||g!=generation){local.close();return@Thread};socket=local;var last=0L;while(active&&g==generation){val now=System.currentTimeMillis();if(now-last>3000){announce(local);last=now;runOnUiThread{if(selected==null&&active&&g==generation)renderPeers()}};try{val p=DatagramPacket(ByteArray(12000),12000);local.receive(p);val j=JSONObject(String(p.data,p.offset,p.length,Charsets.UTF_8));if(j.optInt("ks")!=1)continue;val id=j.optString("id");if(id==uid||id.length !in 1..80)continue;val name=j.optString("name","KS Chat").take(60);peers[id]=Peer(name,p.address,System.currentTimeMillis());when(j.optString("type")){"hello"->emit(local,packet("reply"),p.address);"message"->if(j.optString("to")==uid){val msg=j.optString("text").take(2000);runOnUiThread{history(id).add("← $name: $msg");if(selected==id)renderMessages();else if(selected==null)renderPeers();Toast.makeText(this,name+": "+msg.take(50),Toast.LENGTH_SHORT).show()}}};if(selected==null)runOnUiThread{if(selected==null&&active&&g==generation)renderPeers()}}catch(_:SocketTimeoutException){}catch(_:Exception){}}}catch(e:Exception){runOnUiThread{if(active&&g==generation)Toast.makeText(this,tr("اتصال شبکه برقرار نشد","Network unavailable"),Toast.LENGTH_LONG).show()}}finally{s?.close()}}.start()}
    private fun history(id:String)=logs.getOrPut(id){mutableListOf()}
    private fun render(){root=stack().apply{setBackgroundColor(bg);setPadding(dp(16),dp(12),dp(16),dp(12));layoutDirection=if(KsLanguage.get(this@KsLocalChatActivity)=="en")View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL};setContentView(root);val top=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};top.addView(button("‹"){if(selected!=null){selected=null;render()}else finish()});top.addView(label(if(selected==null)tr("گفتگوها","Chats") else selected?.let{peers[it]?.name}?:"KS Chat",23f).apply{setTypeface(null,Typeface.BOLD)},LinearLayout.LayoutParams(0,-2,1f));top.addView(button("KS"){profile()});root.addView(top);root.addView(label(tr("شبکه محلی • بدون اینترنت","Local network • No internet"),13f).apply{setTextColor(cyan)});val sc=ScrollView(this);content=stack();sc.addView(content);root.addView(sc,LinearLayout.LayoutParams(-1,0,1f));if(selected==null){renderPeers()}else{renderMessages();val row=LinearLayout(this);val input=EditText(this).apply{hint=tr("پیام بنویسید…","Write a message…");setTextColor(white);setHintTextColor(0xff9dbcc2.toInt());background=rounded(panel);setPadding(dp(12),dp(10),dp(12),dp(10));maxLines=4};row.addView(input,LinearLayout.LayoutParams(0,-2,1f));row.addView(button(tr("ارسال","Send")){val t=input.text.toString().trim();val id=selected;val peer=if(id==null)null else peers[id];val s=socket;if(t.isNotEmpty()&&id!=null&&peer!=null&&s!=null){if(t.length>2000){Toast.makeText(this,tr("پیام خیلی طولانی است","Message too long"),Toast.LENGTH_SHORT).show();return@button};worker.execute{try{emit(s,packet("message",t,id),peer.ip);runOnUiThread{history(id).add("→ $t");if(selected==id){input.text.clear();renderMessages()}}}catch(_:Exception){runOnUiThread{Toast.makeText(this,tr("ارسال نشد","Not sent"),Toast.LENGTH_SHORT).show()}}}}else if(t.isNotEmpty())Toast.makeText(this,tr("دستگاه در دسترس نیست","Peer unavailable"),Toast.LENGTH_SHORT).show()});root.addView(row)}}
    private fun renderPeers(){if(!::content.isInitialized||selected!=null)return;content.removeAllViews();add(label(tr("هر دو گوشی باید در یک شبکه و صفحه گفتگو باشند.","Both phones must be on the same network with Chats open."),14f));val list=peers.entries.filter{System.currentTimeMillis()-it.value.time<15000}.sortedBy{it.value.name};if(list.isEmpty())add(label(tr("در حال جستجوی دستگاه‌ها…","Searching for nearby devices…")).apply{setTextColor(cyan)});for((id,p) in list)add(button("●  ${p.name}"){selected=id;render()});add(label(tr("آزمایشی: پیام‌ها رمزگذاری و تأیید دریافت نمی‌شوند.","Experimental: messages are not encrypted or delivery-confirmed."),12f))}
    private fun renderMessages(){val id=selected?:return;content.removeAllViews();for(m in history(id)){val outgoing=m.startsWith("→");val v=label(m).apply{background=rounded(if(outgoing)0xff075c64.toInt() else panel)};content.addView(v,LinearLayout.LayoutParams(-2,-2).apply{gravity=if(outgoing)Gravity.END else Gravity.START;bottomMargin=dp(8);topMargin=dp(4)})}}
    private fun profile(){val e=EditText(this).apply{setText(nick);setSingleLine(true)};android.app.AlertDialog.Builder(this).setTitle(tr("نام نمایشی گفتگو","Chat display name")).setView(e).setPositiveButton(tr("ذخیره","Save")){_,_->nick=e.text.toString().trim().take(60).ifEmpty{"KS Chat"};prefs.edit().putString("name",nick).apply()}.setNegativeButton(tr("لغو","Cancel"),null).show()}
}
