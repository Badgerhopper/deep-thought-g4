package com.deepthought.g4;
final class ObjectEncounter {
 String candidate="";int hits;boolean latched;long absentSince=-1,lastReaction=-180000,lastScan=-1;
 String observe(String found,long now){
  if(lastScan>=0&&now-lastScan>20000){hits=0;candidate="";}lastScan=now;
  if(found.isEmpty()){hits=0;candidate="";if(absentSince<0)absentSince=now;if(now-absentSince>=20000)latched=false;return null;}
  absentSince=-1;if(found.equals(candidate))hits++;else{candidate=found;hits=1;}
  if(hits<3||latched||now-lastReaction<180000)return null;
  latched=true;lastReaction=now;return found;
 }
}
