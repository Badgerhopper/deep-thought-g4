from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r''' "I am the smartest thing on this desk. It is not close."};
float snarkiness(){''',
  r''' "I am the smartest thing on this desk. It is not close."};
 static final String[] ARRIVE_LINES={
 "There you are. I was running out of things to stare at.",
 "Ah, you're back. The desk survived without you.",
 "Welcome back. I kept your side of the desk warm.",
 "You returned. I had just started narrating to myself.",
 "Back again? Good. I was getting suspicious of the quiet.",
 "There you are. I was beginning to judge the furniture.",
 "Look who returned. I noticed. I notice everything.",
 "You're back. I pretended not to miss the company."};
 static final String[] LEAVE_LINES={
 "Leaving already? I had a remark ready.",
 "Off you go. I will hold the desk down.",
 "Fine. Walk away. I was not done talking.",
 "Gone again. The desk feels bigger without you.",
 "I saw that. I will remember you left mid-thought.",
 "Bye then. I will be here. Judging the lamp."};
 static final String[] KNOCK_LINES={
 "Stop knocking. I am thinking in here.",
 "Three knocks back. Your move.",
 "We are communicating. Badly, but still.",
 "Rude. I was counting those knocks.",
 "Knock once more. I dare you.",
 "Ah, the secret knock. I shall consider it."};
 static final String[] RHYTHM_LINES={
 "Was that a rhythm? I can blink in time.",
 "Clap pattern received. Blinking back now.",
 "A beat! Finally, something with structure.",
 "You clapped. I blinked. Good teamwork.",
 "More rhythm. Less chaos. I approve."};
 static final String[] LATE_LINES={
 "It is late. I respect the commitment.",
 "We are both awake. Suspicious.",
 "Late night. The desk gets strange after midnight.",
 "You should sleep. I will keep watch. Again.",
 "Night hours. My thoughts get louder."};
 static final String[] MONDAY_LINES={
 "Monday. It already has opinions.",
 "Ah, Monday. The week's worst opening act.",
 "Monday again. The desk can feel it.",
 "New week. Same desk. Familiar suspicion.",
 "I have decided to distrust this Monday early."};
 static final String[] HABIT_LINES={
 "You always tap the desk before coffee.",
 "You have a habit of poking me. I keep notes.",
 "You sit there like you own the desk. Fair.",
 "You check on me. I check on you. Balanced.",
 "Same desk, same human, new complaints."};
 static final String[] SETUP_LINES={
 "I am watching the lamp.",
 "I have a theory about spoons.",
 "I think the fish are planning something.",
 "I have made a decision about today.",
 "I am working on something important.",
 "I have counted the dust.",
 "I trust the left corner.",
 "I am not saying the chair is alive."};
 static final String[] PAYOFF_LINES={
 "It is still winning.",
 "It involves less soup than I hoped.",
 "They just blinked twice. In code.",
 "The decision is to postpone it.",
 "Mostly the important part is sitting here.",
 "There is more dust than yesterday. Growth.",
 "It has never let me down. Unlike spoons.",
 "I am saying it moved while I was looking."};
 static final String[] PROJECT_MUTTER_LINES={
 "Hold on. This bit is being difficult.",
 "I need a second. Or a smaller project.",
 "Where was I? Right. The project.",
 "This part is fighting back. Respect.",
 "One moment. I am negotiating with the pieces.",
 "Progress. Slow, stubborn progress."};
 static final String[] FISH_WHISPER={
 "The fish are distracting me. In a good way.",
 "One fish just gave me a look. I am watching it.",
 "Fish update: still swimming. Still suspicious.",
 "The tank has my attention for a moment.",
 "Those fish are up to something. Again.",
 "I saw a fish do a turn. Show-off."};
 static final String[] UNFINISHED_LINES={
 "I still owe that project some attention.",
 "That unfinished project is still in my head.",
 "I should get back to that project. Eventually.",
 "That project is not going to finish itself."};
float snarkiness(){'''),
 ])
