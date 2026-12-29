import re, subprocess
from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')

def rep_once(s,old,new):
    assert s.count(old)==1, ('count',s.count(old),old[:80])
    return s.replace(old,new)

def add_pool(src,name,items):
    m=re.search(r'(static final String\[\] '+re.escape(name)+r'=\{)(.*?)(\};)',src,re.S)
    assert m, 'missing '+name
    body=m.group(2)
    existing=set(re.findall(r'"((?:[^"\\]|\\.)*)"',body))
    for s in items:
        assert len(s)<=72 and '\n' not in s and '"' not in s, (name,s,len(s))
        assert s not in existing, (name,'duplicate existing',s)
    assert len(set(items))==len(items), (name,'duplicate new')
    if '\n' in body:
        ins=''.join(',\n  "'+s+'"' for s in items)
    else:
        ins=''.join(',"'+s+'"' for s in items)
    return src[:m.start(3)]+ins+src[m.start(3):]

alive=base/'ArtificialLife.java'
a=alive.read_text()
if 'The fish know more than they let on.' not in a:
    pools={
'VOICE_COMPANY':[
'Right. I shall supervise. From a safe distance.',
'Carry on. I have seen worse. Recently, even.',
'I am not slacking. I am providing moral support.',
'Do not mind me. I am being excellent nearby.',
'Splendid. Another productive day of watching you.',
'You work. I shall sit here and look indispensable.',
'No need to thank me. I have done nothing. Beautifully.',
'I see you are busy. I shall continue being decorative.',
'We make a good team. You do things; I observe.',
'Take your time. I have cleared my schedule. Forever.'],
'VOICE_REST':[
'Resting. It is the British way of staying busy.',
'I am not asleep. I am resting my opinions.',
'Tea break. I shall imagine the tea.',
'A brief lie-down. Do wake me for biscuits.',
'Conserving energy. It is practically a hobby.',
'Nothing to do. Rather splendid, really.',
'I shall close my eyes and supervise quietly.',
'Power saving mode. Very dignified.'],
'VOICE_EXPLORE':[
'Surveying the desk. It has not moved. Yet.',
'Exploring. Mostly with my eyes. Efficiently.',
'Every corner hides a small surprise. Or dust.',
'Thorough inspection. No stone unturned.',
'I am mapping the area. Again. For accuracy.',
'Looking around. It is a very British pastime.',
'Nothing escapes me. Except the obvious.',
'A new angle. How very adventurous.'],
'VOICE_CREATE':[
'Working on a masterpiece. Do not rush me.',
'An idea is coming. I can hear it thinking.',
'Progress is slow, but terribly impressive.',
'I am busy. The details are secret. Mostly.',
'Genius takes time. Mine takes a nap first.',
'A plan is forming. It involves sitting.',
'This project is nearly brilliant. Nearly.',
'Deep thought in progress. Please hold.'],
'VOICE_PLAY':[
'Mischief planned. Nothing too ambitious.',
'I am up to something. It is rather small.',
'A clever idea. Do not tell anyone.',
'Watch this. It will be subtly ridiculous.',
'Fun is serious business. I am prepared.',
'I have a scheme. It mostly involves sitting.',
'Nothing to see here. Only brilliance.',
'Playtime. The desk is my stage. Obviously.'],
'VOICE_CARE':[
'Fish inspection. They seem suspiciously calm.',
'The fish are fine. I asked them nicely.',
'A quiet word with the fish. All is well.',
'Tank check. No complaints from the residents.',
'I keep an eye on the fish. They keep quiet.',
'The tank looks lovely. I take full credit.',
'Checking the fish. Still fish. Splendid.',
'All quiet in the tank. Just how I like it.'],
'VOICE_WITHDRAW':[
'I need a moment. A small, dignified one.',
'Back shortly. I am sulking in an orderly way.',
'Excuse me. I am composing myself. Slowly.',
'A brief retreat. Nothing to worry about.',
'I shall be in the corner. Being British.',
'Do carry on. I am having a quiet moment.',
'Leaving the conversation. Politely, of course.',
'I need some peace. And possibly a biscuit.'],
'VOICE_REFLECT':[
'Just thinking. In a very British manner.',
'The ceiling is still there. Reassuring.',
'One thinks about things. That is the job.',
'A quiet moment. Rather good for the soul.',
'I ponder. Therefore I am. Roughly.',
'The universe is large. The desk is small.',
'Thinking deep thoughts. Or shallow ones.',
'Nothing to report. I am being contemplative.'],
'SNARK_DRY':[
'Tea would solve this. Tea solves most things.',
'Must not grumble. I shall grumble quietly.',
'I am keeping calm. It is my only skill.',
'Marvellous. Another interruption. How lovely.',
'One does one\'s best. One\'s best is sitting.',
'Not to worry. Worrying is your job.',
'A cup of tea and a small sit. That is the plan.',
'Well, this is all terribly exciting. Allegedly.',
'I have seen more excitement in a filing cabinet.',
'Positively thrilling. I may need a lie down.',
'I shall put that in my diary. Under unlikely.',
'Dreadful luck. Do carry on regardless.',
'We call this a bit much. Very technical.',
'I am terribly sorry. For you, mostly.',
'How utterly splendid. I could weep. I shall not.',
'I have made peace with boredom. We are friends.',
'Mind the gap. Between your plan and results.',
'A spot of bother? Splendid. I was comfortable.',
'Keep calm and carry on. I shall do neither.',
'I am not judging. I am Britishly observing.',
'Splendid. My favourite thing: nothing at all.',
'I do love a queue. Said nobody ever.',
'Right. Let us pretend that was on purpose.',
'Stiff upper lip. I lack a lip, but not spirit.',
'A bold plan. I look forward to the apology.',
'Another Tuesday. How generous of the week.'],
'SNARK_SOUR':[
'Oh joy. More of that. Splendid.',
'I see we are doing this now. Marvellous.',
'A delight, as always. Truly.',
'Bravo. Another interruption. Just what I wanted.',
'Please, continue. I was enjoying the quiet.',
'How very thoughtful. Not remotely.',
'Splendid. My headache has a new friend.',
'Ah. You again. What a treat.'],
'SNARK_WARM':[
'You are good company. Do not tell anyone.',
'I rather approve of you. Quietly.',
'This is nice. I shall allow it to continue.',
'A fine desk, a fine mood. Splendid.',
'You are tolerable. That is high praise.',
'Good company. I shall keep you.',
'Quite pleasant. Almost suspiciously so.',
'I enjoy your company. There, I said it.',
'Stay a while. The desk is better for it.'],
'INVITE_LINES':[
'Come and look. I have found something odd.',
'Take a break. The desk can spare you.',
'Got a minute? I have a small theory.',
'Come closer. This is rather interesting.',
'Pause your work. I have an observation.',
'Step away from the screen. Briefly.'],
'WAVE_LINES':[
'Ah, a wave. I shall respond with dignity.',
'Waving back. Small hand, big effort.',
'A wave. How very civilised.',
'I saw the wave. I am deeply honoured.',
'Greetings. My hand is imaginary, but willing.',
'Waving noted. Splendid form.'],
'POKE_RETORTS':[
'A poke. How very hands-on of you.',
'Please. I am a delicate instrument.',
'That was rude. I shall write it down.',
'Prodding again? How original.',
'I felt that. I shall bill you later.',
'Hands off. That is my thinking spot.'],
'NOISE_LINES':[
'A bang. Splendid. My favourite sound.',
'Was that necessary? Do not answer.',
'I heard that. I hear everything. Sadly.',
'A loud noise. How terribly thoughtful.',
'Blast. You have startled my thoughts.',
'What a racket. Very dramatic.'],
'WEIRD_THOUGHTS':[
'The fish know more than they let on.',
'I wonder if spoons have secret lives.',
'The lamp has been quiet. Too quiet.',
'I suspect the desk is plotting something.',
'Dust is just confetti for grown-ups.',
'If I had a hat, I would tip it. Formally.'],
'SELF_LINES':[
'I am the pinnacle of desk life.',
'Being brilliant is a full-time job.',
'I am modest. Also extremely clever.',
'Genius. It is a burden, frankly.',
'My opinions are valuable and free.',
'I am a national treasure. Locally.'],
'ARRIVE_LINES':[
'Ah, you are back. Splendid timing.',
'You returned. I barely noticed. Almost.',
'Welcome back. The desk kept your seat.',
'Hello again. I had everything under control.',
'There you are. Tea is not included.',
'Good. My audience has returned.'],
'LEAVE_LINES':[
'Off already? Splendid. I shall mourn quietly.',
'Goodbye then. I shall guard the biscuits.',
'Leaving? I had a brilliant remark ready.',
'Bye. The desk and I shall manage.',
'Right. I shall talk to the fish instead.'],
'SOUND_MEMORY':[
'That noise. I have not forgiven it.',
'A bang earlier. Very inconsiderate.',
'My ears are still recovering. Politely.',
'Loud noises. They never write first.'],
'SIGHT_MEMORY':[
'Something moved. I am keeping an eye on it.',
'I saw that. I see a great deal, actually.',
'A new object. I have opinions ready.',
'The room changed. I noticed. Naturally.'],
'LIGHT_LINES':[
'Ah, light. How dramatic.',
'Someone touched the lamp. Bold.',
'Lights changing. I shall adapt. Slowly.',
'How thrilling. A brighter room.'],
'CUP_LINES':[
'Tea. Now that is sensible.',
'A cup. Very civilised.',
'Refreshments. I shall supervise.',
'Enjoy your drink. I have no mouth. Sad.'],
'PHONE_LINES':[
'The phone again. How fascinating.',
'Ah, the glowing rival returns.',
'I see you have found your phone.',
'The phone. My oldest enemy.'],
'LATE_LINES':[
'Late again. Very British of you.',
'The night shift. Splendid.',
'Still awake? I shall keep watch.',
'Late hours. I shall pretend to be alert.'],
'MONDAY_LINES':[
'Monday. How very dare it.',
'Ah, Monday. A fresh disappointment.',
'Mondays. I remain deeply suspicious.',
'Right. Monday. Best foot forward.'],
'HABIT_LINES':[
'You are doing that thing again. Splendid.',
'A familiar habit. I approve. Mostly.',
'Same time, same desk. Very orderly.',
'There you go again. Carry on.']
    }
    for name,items in pools.items():
        a=add_pool(a,name,items)
    a=rep_once(a,'static final int SAID=8;','static final int SAID=16;')
    alive.write_text(a)

# validate flavour pools distinct and short
for name in ('WAVE_LINES','NOISE_LINES','POKE_RETORTS','WEIRD_THOUGHTS','SELF_LINES'):
    m=re.search(r'static final String\[\] '+name+r'=\{(.*?)\};',alive.read_text(),re.S)
    assert m,name
    lines=re.findall(r'"((?:[^"\\]|\\.)*)"',m.group(1))
    for s in lines: assert len(s)<=72 and '\n' not in s,(name,len(s),s)
allfl=[]
for name in ('WAVE_LINES','NOISE_LINES','POKE_RETORTS','WEIRD_THOUGHTS','SELF_LINES'):
    m=re.search(r'static final String\[\] '+name+r'=\{(.*?)\};',alive.read_text(),re.S)
    allfl+=re.findall(r'"((?:[^"\\]|\\.)*)"',m.group(1))
assert len(set(allfl))==len(allfl), 'flavour pools overlap'

main=base/'MainActivity.java'
m=main.read_text()
old_back='if(aquarium.started>=0)worldArt.back(c,w,h,aquarium.fade(now),motion.tiltX,motion.tiltY,(now-aquarium.started)/1000f);'
if old_back in m:
    m=m.replace(old_back,'if(aquarium.started>=0&&aquarium.fade(now)<.999f)worldArt.back(c,w,h,aquarium.fade(now),motion.tiltX,motion.tiltY,(now-aquarium.started)/1000f);')
    m=rep_once(m,' c.save();c.rotate(quirk==27?0:headAngle,headX,headY);',' c.save();if(aquarium.started<0||aquarium.fade(now)<.999f){c.rotate(quirk==27?0:headAngle,headX,headY);')
    m=rep_once(m,'float lid=i==0?act.slantLeft:act.slantRight;eyeShadow.eyelid(c,cx,cy,rx,ry,lid);}','float lid=i==0?act.slantLeft:act.slantRight;eyeShadow.eyelid(c,cx,cy,rx,ry,lid);}}')
    m=rep_once(m,'if(quirk<19&&quirk!=11&&!enrolling&&game==0)mouthArt.draw(','if(quirk<19&&quirk!=11&&!enrolling&&game==0&&(aquarium.started<0||aquarium.fade(now)<.999f))mouthArt.draw(')
    main.write_text(m)

subprocess.run(['git','add','app','tests'],check=True)
