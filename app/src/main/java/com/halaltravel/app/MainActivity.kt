package com.halaltravel.app
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val bg=Color(0xFF102B28)
private val panel=Color(0xFF1B3A35)
private val sand=Color(0xFFD9C69A)
private val muted=Color(0xFFB6C4BD)
class MainActivity:ComponentActivity(){
 private val ask=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)ask.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION));setContent{HalalApp()}}
}
@Composable fun HalalApp(){
 var tab by remember{mutableIntStateOf(0)}
 var query by remember{mutableStateOf("London, United Kingdom")}
 MaterialTheme(colorScheme=darkColorScheme(primary=sand,background=bg,surface=panel,onSurface=Color.White,onBackground=Color.White)){
 Scaffold(containerColor=bg,bottomBar={NavigationBar(containerColor=panel){listOf("Discover","Live map","Halal guide","Reviews").forEachIndexed{i,s->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(when(i){0->Icons.Default.Explore;1->Icons.Default.Map;2->Icons.Default.Restaurant;else->Icons.Default.RateReview},null)},label={Text(s,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=bg,selectedTextColor=sand,indicatorColor=sand,unselectedIconColor=muted,unselectedTextColor=muted))}}}){p->
 Column(Modifier.fillMaxSize().padding(p).padding(horizontal=15.dp)){
  Row(Modifier.fillMaxWidth().padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("HALAL",color=sand,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp);Text("TRAVEL",fontSize=24.sp,fontWeight=FontWeight.Black)};Text("LIVE DISCOVERY",color=muted,fontSize=9.sp)}
  when(tab){
   0->{Text("Explore the world.",fontSize=27.sp,fontWeight=FontWeight.Bold);Text("Discover mosques, prayer spaces and halal food across the UK and worldwide. Choose a destination to explore.",color=muted,fontSize=12.sp,modifier=Modifier.padding(vertical=8.dp));OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Search any city or country")},leadingIcon={Icon(Icons.Default.Search,null)},shape=RoundedCornerShape(12.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("London, UK","Manchester, UK","Birmingham, UK").forEach{city->FilterChip(selected=query==city,onClick={query=city},label={Text(city,fontSize=10.sp)})}};Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("New York, USA","Istanbul, Türkiye","Kuala Lumpur, Malaysia").forEach{city->FilterChip(selected=query==city,onClick={query=city},label={Text(city,fontSize=10.sp)})}};LiveMap(query,Modifier.weight(1f))}
   1->{Text("Explore around you",fontSize=25.sp,fontWeight=FontWeight.Bold);Text("Allow location access or search for a city or address.",color=muted,fontSize=12.sp,modifier=Modifier.padding(vertical=8.dp));OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("e.g. London, Manchester, New York, Tokyo")},leadingIcon={Icon(Icons.Default.Search,null)},shape=RoundedCornerShape(12.dp));LiveMap(query,Modifier.weight(1f).padding(top=8.dp))}
   2->{Text("Halal confidence",fontSize=25.sp,fontWeight=FontWeight.Bold);Text("A map tag is a discovery clue, not proof of halal certification.",color=muted,fontSize=12.sp,modifier=Modifier.padding(vertical=10.dp));listOf(Triple("CERTIFIED","Only use after checking a current certificate and issuing body.",Color(0xFF8ED6A5)),Triple("VENUE CONFIRMED","The venue directly confirmed halal status; show date and scope.",sand),Triple("COMMUNITY / MAP DATA","OpenStreetMap tags are useful clues, not certification evidence.",Color(0xFFFFC477)),Triple("UNCONFIRMED","No reliable evidence yet. Contact the venue before relying on the listing.",Color(0xFFFF9288))).forEach{v->Surface(color=panel,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().padding(bottom=9.dp)){Column(Modifier.padding(14.dp)){Text(v.first,color=v.third,fontWeight=FontWeight.Bold,fontSize=10.sp);Text(v.second,color=Color.White,fontSize=12.sp,modifier=Modifier.padding(top=5.dp))}}};Text("Source: OpenStreetMap contributors. Coverage varies by area.",color=muted,fontSize=10.sp)}
   else->{Text("Reviews & photos",fontSize=25.sp,fontWeight=FontWeight.Bold);Text("Trustpilot scores will only be shown when a venue has a matching profile and permitted widget/API access. We will not invent ratings.",color=muted,fontSize=12.sp,lineHeight=18.sp,modifier=Modifier.padding(vertical=10.dp));Surface(color=panel,shape=RoundedCornerShape(15.dp)){Column(Modifier.padding(15.dp)){Text("Traveller reviews",fontWeight=FontWeight.Bold,fontSize=17.sp);Text("A native system for ratings, written reviews and photo uploads needs user accounts, image storage and moderation. This is planned as a connected service, not fake local-only reviews.",color=muted,fontSize=12.sp,lineHeight=18.sp,modifier=Modifier.padding(top=6.dp))}};Spacer(Modifier.height(12.dp));Text("Confirm opening hours, prayer access and halal claims directly with each venue.",color=muted,fontSize=11.sp)}
  }
 }
}}
}
@Composable private fun LiveMap(q:String,modifier:Modifier=Modifier){
 val html=remember(q){mapPage(q)}
 AndroidView(modifier=modifier.fillMaxWidth(),factory={ctx->WebView(ctx).apply{settings.javaScriptEnabled=true;settings.domStorageEnabled=true;settings.setGeolocationEnabled(true);settings.loadsImagesAutomatically=true;webChromeClient=object:WebChromeClient(){override fun onGeolocationPermissionsShowPrompt(origin:String?,callback:GeolocationPermissions.Callback?){callback?.invoke(origin,true,false)}};webViewClient=WebViewClient();tag=q;loadDataWithBaseURL("https://halaltravel.app/",html,"text/html","UTF-8",null)}},update={view->if(view.tag!=q){view.tag=q;view.loadDataWithBaseURL("https://halaltravel.app/",mapPage(q),"text/html","UTF-8",null)}})
}
private fun mapPage(query:String):String{
 val safe=query.replace("\\","\\\\").replace("'","\\'").replace("\n"," ")
 return """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"><link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"><style>html,body,#map{height:100%;margin:0;background:#102b28;font:13px Arial}.key{position:absolute;z-index:999;bottom:10px;left:8px;background:#102b28;color:white;padding:7px;border-radius:8px}</style></head><body><div id="map"></div><div class="key">Blue: prayer · Green: halal-tagged · Open in Google Maps</div><script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script><script>
const map=L.map('map').setView([20,0],2);L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'© OpenStreetMap contributors'}).addTo(map);let pins=L.layerGroup().addTo(map);
function info(t){let n=t.name||t['name:en']||t.brand||'Unnamed place',a=[t['addr:housenumber'],t['addr:street'],t['addr:city']||t['addr:town']].filter(Boolean).join(', '),k=t.amenity==='place_of_worship'?'Mosque / worship':t.amenity==='prayer_room'?'Prayer room':t['diet:halal']==='yes'?'Halal-tagged food':'Food venue';return '<b>'+n+'</b><br>'+k+'<br>'+(a||'Address not recorded')+'<br><small>'+(t['diet:halal']==='yes'||(t.cuisine||'').toLowerCase().includes('halal')?'Community/map halal tag; not certification proof':'Confirm details with venue')+'</small><br><a target="_blank" href="https://www.google.com/maps/search/?api=1&query='+encodeURIComponent(n+' '+a)+'">Open in Google Maps</a>'}
async function places(lat,lon){pins.clearLayers();let q='[out:json][timeout:20];(node(around:15000,'+lat+','+lon+')["amenity"="place_of_worship"]["religion"="muslim"];way(around:15000,'+lat+','+lon+')["amenity"="place_of_worship"]["religion"="muslim"];node(around:15000,'+lat+','+lon+')["amenity"="prayer_room"];way(around:15000,'+lat+','+lon+')["amenity"="prayer_room"];node(around:15000,'+lat+','+lon+')["amenity"="restaurant"];way(around:15000,'+lat+','+lon+')["amenity"="restaurant"];node(around:15000,'+lat+','+lon+')["diet:halal"="yes"];way(around:15000,'+lat+','+lon+')["diet:halal"="yes"];node(around:15000,'+lat+','+lon+')["cuisine"~"halal",i];way(around:15000,'+lat+','+lon+')["cuisine"~"halal",i];);out center tags;';try{let r=await fetch('https://overpass-api.de/api/interpreter',{method:'POST',body:q}),d=await r.json();d.elements.forEach(e=>{let t=e.tags||{},a=e.lat||(e.center&&e.center.lat),b=e.lon||(e.center&&e.center.lon);if(!a||!b)return;let prayer=t.amenity==='place_of_worship'||t.amenity==='prayer_room',halal=t['diet:halal']==='yes',c=prayer?'#328cff':halal?'#27ae60':'#d49b40';L.circleMarker([a,b],{radius:7,color:'#fff',weight:1,fillColor:c,fillOpacity:1}).bindPopup(info(t)).addTo(pins)})}catch(e){console.log('Map data unavailable',e)}}
function locate(){if(navigator.geolocation)navigator.geolocation.getCurrentPosition(p=>{let a=p.coords.latitude,b=p.coords.longitude;map.setView([a,b],14);L.circleMarker([a,b],{radius:8,color:'white',fillColor:'#1769ff',fillOpacity:1}).bindPopup('Your device location').addTo(map);places(a,b)},()=>{map.setView([20,0],2)},{enableHighAccuracy:true,timeout:12000});else map.setView([20,0],2)}
const status=document.createElement('div');status.style='position:absolute;z-index:1000;top:8px;left:8px;right:8px;background:#1b3a35;color:white;padding:9px 11px;border-radius:9px;font:12px Arial';status.textContent='Loading map…';document.body.appendChild(status);async function search(q){if(!q){status.textContent='Search for a city or allow location access.';map.setView([20,0],2);return}status.textContent='Finding '+q+'…';try{let r=await fetch('https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q='+encodeURIComponent(q));if(!r.ok)throw new Error('Search failed');let d=await r.json();if(d.length){let a=+d[0].lat,b=+d[0].lon;map.setView([a,b],14);status.textContent='Searching nearby places…';await places(a,b)}else status.textContent='No matching destination found. Try a larger city.'}catch(e){status.textContent='Could not load destination. Check internet access and try again.'}}
search('${safe}');
</script></body></html>"""
}
