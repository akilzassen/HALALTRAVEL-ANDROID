package com.halaltravel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private val Deep=Color(0xFF102B28)
private val SurfaceGreen=Color(0xFF1B3A35)
private val Sand=Color(0xFFD9C69A)
private val Soft=Color(0xFFB6C4BD)
private val White=Color(0xFFF7F5EF)
data class Place(val name:String,val country:String,val detail:String)
private val places=listOf(
 Place("Kuala Lumpur","Malaysia","Build an itinerary around neighbourhoods, prayer facilities and local food markets."),
 Place("Istanbul","Türkiye","Explore both sides of the city and check opening times, transport and restaurant credentials."),
 Place("London","United Kingdom","Compare areas, prayer spaces, transport links and restaurant-level halal evidence."),
 Place("Singapore","Singapore","Plan by district and verify each restaurant's current certification or confirmation."),
 Place("Tokyo","Japan","Research halal-friendly areas in advance; check ingredients, preparation and cross-contact directly.")
)
data class Mosque(val name:String,val city:String,val note:String)
private val mosques=listOf(
 Mosque("Masjid Negara","Kuala Lumpur, Malaysia","National mosque and visitor information should be checked before travel."),
 Mosque("Tokyo Camii","Tokyo, Japan","Check visitor access and prayer arrangements before arriving."),
 Mosque("London Central Mosque","London, United Kingdom","Check current visitor guidance and prayer times."),
 Mosque("Sultan Ahmed Mosque","Istanbul, Türkiye","Respect visitor access guidance and prayer-time arrangements.")
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{TravelApp()}}}
@Composable fun TravelApp(){
 var tab by remember{mutableIntStateOf(0)}
 var search by remember{mutableStateOf("")}
 var saved by remember{mutableStateOf(setOf<String>())}
 var foodFilter by remember{mutableStateOf("All")}
 MaterialTheme(colorScheme=darkColorScheme(primary=Sand,background=Deep,surface=SurfaceGreen,onSurface=White,onBackground=White)){
 Scaffold(containerColor=Deep,bottomBar={NavigationBar(containerColor=SurfaceGreen){listOf("Explore","Food guide","Mosques","Saved").forEachIndexed{i,label->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(when(i){0->Icons.Default.Explore;1->Icons.Default.Restaurant;2->Icons.Default.Mosque;else->Icons.Default.Bookmark},null)},label={Text(label,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Deep,selectedTextColor=Sand,indicatorColor=Sand,unselectedIconColor=Soft,unselectedTextColor=Soft))}}}){pad->
 Column(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp)){
 Row(Modifier.fillMaxWidth().padding(vertical=15.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("HALAL",color=Sand,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp);Text("TRAVEL",fontSize=25.sp,fontWeight=FontWeight.Black)};Surface(color=SurfaceGreen,shape=RoundedCornerShape(50)){Text("  GLOBAL GUIDE  ",Modifier.padding(vertical=9.dp),fontSize=9.sp,color=Soft)}}
 when(tab){
 0->{
  Text("See the world, travel with confidence.",fontSize=27.sp,fontWeight=FontWeight.Bold,lineHeight=32.sp)
  Text("Destinations, food guidance and prayer-friendly planning.",color=Soft,fontSize=13.sp,modifier=Modifier.padding(top=6.dp,bottom=13.dp))
  OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),placeholder={Text("Search a destination…")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true,shape=RoundedCornerShape(14.dp))
  Surface(color=SurfaceGreen,shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth().padding(vertical=13.dp)){Column(Modifier.padding(15.dp)){Text("TRAVEL SMARTER",color=Sand,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp);Text("Halal information should be transparent.",fontSize=17.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=4.dp));Text("Every food listing will show its evidence level, source and last-checked date. No blanket assumptions by country.",fontSize=11.sp,color=Soft,modifier=Modifier.padding(top=5.dp))}}
  Text("Explore destinations",fontSize=18.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(bottom=8.dp))
  val shown=places.filter{it.name.contains(search,true)||it.country.contains(search,true)||it.detail.contains(search,true)}
  LazyColumn(contentPadding=PaddingValues(bottom=18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(shown){p->Surface(color=SurfaceGreen,shape=RoundedCornerShape(17.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(15.dp)){Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(p.country.uppercase(),color=Sand,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp);Text(p.name,fontSize=20.sp,fontWeight=FontWeight.Bold)};IconButton(onClick={saved=if(p.name in saved)saved-p.name else saved+p.name}){Icon(if(p.name in saved)Icons.Default.Bookmark else Icons.Default.BookmarkBorder,null,tint=Sand)}};Text(p.detail,color=Soft,fontSize=12.sp,lineHeight=17.sp)}}}}
 }
 1->Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("Halal food confidence",fontSize=27.sp,fontWeight=FontWeight.Bold)
  Text("A clear evidence system — not a guess based on a restaurant's location or cuisine.",color=Soft,fontSize=12.sp,lineHeight=17.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("All","Verified","Confirmed","Partial","Unverified").forEach{FilterChip(selected=foodFilter==it,onClick={foodFilter=it},label={Text(it,fontSize=10.sp)})}}
  val tiers=listOf(Triple("VERIFIED","Certification or authoritative evidence is recorded, with the issuing body and validity checked where available.",Color(0xFF8ED6A5)),Triple("RESTAURANT-CONFIRMED","The restaurant has directly confirmed its halal status. Scope and date of confirmation are shown.",Sand),Triple("PARTIAL","Some items or processes are confirmed, but the whole menu or kitchen is not established as halal.",Color(0xFFFFC477)),Triple("UNVERIFIED","No reliable confirmation is available yet. Treat this listing as unconfirmed.",Color(0xFFFF9288)))
  val filtered=tiers.filter{foodFilter=="All"||it.first.contains(foodFilter.uppercase().replace("CONFIRMED","RESTAURANT-CONFIRMED"))||it.first==foodFilter.uppercase()}
  LazyColumn(contentPadding=PaddingValues(bottom=18.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){items(filtered){tier->Surface(color=SurfaceGreen,shape=RoundedCornerShape(15.dp)){Column(Modifier.padding(15.dp)){Text(tier.first,color=tier.third,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp);Text(tier.second,color=White,fontSize=12.sp,lineHeight=18.sp,modifier=Modifier.padding(top=6.dp))}}};item{Text("No live restaurant directory is connected in this starter build. Listings must be sourced and checked before being presented as current.",color=Soft,fontSize=10.sp,lineHeight=15.sp)}}
 }
 2->{
  Text("Prayer spaces",fontSize=27.sp,fontWeight=FontWeight.Bold)
  Text("A starting list of well-known mosques. Confirm visitor access, prayer times and local arrangements before visiting.",color=Soft,fontSize=12.sp,lineHeight=17.sp,modifier=Modifier.padding(bottom=8.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=18.dp)){items(mosques){m->Surface(color=SurfaceGreen,shape=RoundedCornerShape(15.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Mosque,null,tint=Sand,modifier=Modifier.size(28.dp));Column(Modifier.padding(start=12.dp)){Text(m.name,fontWeight=FontWeight.Bold,fontSize=16.sp);Text(m.city,color=Sand,fontSize=11.sp);Text(m.note,color=Soft,fontSize=11.sp,lineHeight=15.sp,modifier=Modifier.padding(top=4.dp))}}}}}
 }
 else->Column(verticalArrangement=Arrangement.spacedBy(10.dp)){Text("Saved places",fontSize=27.sp,fontWeight=FontWeight.Bold);Text(if(saved.isEmpty())"Save destinations from Explore to build your trip shortlist." else saved.size.toString()+" saved destination(s)",color=Soft);saved.forEach{Surface(color=SurfaceGreen,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()){Text(it,Modifier.padding(16.dp),fontWeight=FontWeight.SemiBold)}}}
 }
 }
}}
}
