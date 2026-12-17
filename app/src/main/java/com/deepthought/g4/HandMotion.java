package com.deepthought.g4;
/** Shared, allocation-free reach/contact/release timing. Scene time is normalized to 0..75. */
final class HandMotion {
 static float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 static float reach(float q,float in,float out){return ease((q-in)/6)*ease((out-q)/7);}
 static float adjust(float q,float phase){return .025f*(float)Math.sin(q*.27f+phase);}
 static float gap(float contact){return (1-contact)*.55f;}
}
