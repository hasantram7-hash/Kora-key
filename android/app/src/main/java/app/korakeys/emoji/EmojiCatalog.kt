package app.korakeys.emoji

import android.content.Context

enum class EmojiCategory(val id: String, val label: String, val icon: String) {
    RECENT("recent", "Recent", "🕒"),
    FREQUENT("frequent", "Top", "🔥"),
    FAVORITES("favorites", "Fav", "★"),
    SMILEYS("smileys", "Smileys", "😀"),
    PEOPLE("people", "People", "👋"),
    ANIMALS("animals", "Animals", "🐶"),
    NATURE("nature", "Nature", "🌿"),
    FOOD("food", "Food", "🍎"),
    DRINKS("drinks", "Drinks", "☕"),
    TRAVEL("travel", "Travel", "✈️"),
    PLACES("places", "Places", "🏠"),
    ACTIVITIES("activities", "Activity", "🎉"),
    SPORTS("sports", "Sports", "⚽"),
    OBJECTS("objects", "Objects", "💡"),
    SYMBOLS("symbols", "Symbols", "❤️"),
    FLAGS("flags", "Flags", "🏳️"),
    KAOMOJI("kaomoji", "Kaomoji", "^_^"),
    EMOTICONS("emoticons", "Emoticons", ":-)"),
    SPECIAL("special", "Special", "§"),
    MATH("math", "Math", "∑"),
    CURRENCY("currency", "Currency", "$"),
}

data class EmojiEntry(
    val char: String,
    val name: String,
    val keywords: String,
    val category: EmojiCategory,
    val supportsSkinTone: Boolean = false,
)

data class SkinToneOption(val id: String, val label: String, val modifier: String, val swatch: String)

object EmojiCatalog {
    val SKIN_TONES: List<SkinToneOption> = listOf(
        SkinToneOption("default", "Default", "", "✋"),
        SkinToneOption("light", "Light", "\uD83C\uDFFB", "✋🏻"),
        SkinToneOption("medium_light", "Medium Light", "\uD83C\uDFFC", "✋🏼"),
        SkinToneOption("medium", "Medium", "\uD83C\uDFFD", "✋🏽"),
        SkinToneOption("medium_dark", "Medium Dark", "\uD83C\uDFFE", "✋🏾"),
        SkinToneOption("dark", "Dark", "\uD83C\uDFFF", "✋🏿"),
    )

    private val toneModifiers = listOf(
        "\uD83C\uDFFB", "\uD83C\uDFFC", "\uD83C\uDFFD", "\uD83C\uDFFE", "\uD83C\uDFFF"
    )

    fun applySkinTone(entry: EmojiEntry, toneModifier: String): String {
        if (!entry.supportsSkinTone || toneModifier.isEmpty()) return entry.char
        val clean = entry.char.replace("\uFE0F", "")
        val zwjIndex = clean.indexOf('\u200D')
        return if (zwjIndex > 0) {
            clean.substring(0, zwjIndex) + toneModifier + clean.substring(zwjIndex)
        } else {
            clean + toneModifier
        }
    }

    fun stripSkinTone(value: String): String {
        var result = value
        toneModifiers.forEach { result = result.replace(it, "") }
        return result
    }

    private fun e(char: String, name: String, keywords: String, category: EmojiCategory, skin: Boolean = false) =
        EmojiEntry(char, name, keywords, category, skin)

    val all: List<EmojiEntry> = buildList {
        // Smileys
        val s = EmojiCategory.SMILEYS
        addAll(listOf(
            e("😀", "grinning face", "happy smile grin", s),
            e("😃", "grinning big eyes", "happy joy smile", s),
            e("😄", "grinning smiling eyes", "happy laugh joy", s),
            e("😁", "beaming face", "grin teeth happy", s),
            e("😆", "squinting laugh", "haha lol funny", s),
            e("😅", "sweat smile", "relief nervous laugh", s),
            e("🤣", "rofl", "laugh rolling floor funny", s),
            e("😂", "joy tears", "laugh cry funny lol", s),
            e("🙂", "slightly smiling", "smile fine calm", s),
            e("🙃", "upside down", "sarcasm silly playful", s),
            e("🫠", "melting face", "hot awkward shy", s),
            e("😉", "winking face", "wink flirt playful", s),
            e("😊", "blushing smile", "warm happy cute", s),
            e("😇", "halo angel", "innocent good blessed", s),
            e("🥰", "hearts smiling", "love adore crush", s),
            e("😍", "heart eyes", "love crush amazing", s),
            e("🤩", "star struck", "wow excited fan", s),
            e("😘", "blowing kiss", "kiss love mw", s),
            e("😗", "kissing face", "kiss whistle", s),
            e("😚", "kissing closed eyes", "kiss sweet", s),
            e("😙", "kissing smiling eyes", "kiss cute", s),
            e("🥲", "smiling tear", "grateful proud sad", s),
            e("😋", "yum face", "delicious tasty food", s),
            e("😛", "tongue out", "playful silly", s),
            e("😜", "wink tongue", "crazy joke playful", s),
            e("🤪", "zany face", "wild goofy silly", s),
            e("😝", "squinting tongue", "silly playful", s),
            e("🤑", "money face", "rich cash dollar", s),
            e("🤗", "hugging face", "hug warm care", s),
            e("🤭", "hand over mouth", "oops giggle shy", s),
            e("🫢", "eyes open hand", "gasp shock oops", s),
            e("🫣", "peeking eye", "shy scared look", s),
            e("🤫", "shushing face", "quiet secret shh", s),
            e("🤔", "thinking face", "hmm wonder idea", s),
            e("🫡", "saluting face", "respect yes sir", s),
            e("🤐", "zipper mouth", "secret silent quiet", s),
            e("🤨", "raised eyebrow", "doubt skeptic sus", s),
            e("😐", "neutral face", "meh blank flat", s),
            e("😑", "expressionless", "blank annoyed", s),
            e("😶", "no mouth", "speechless quiet", s),
            e("🫥", "dotted line face", "invisible shy", s),
            e("😏", "smirking face", "smug sly wink", s),
            e("😒", "unamused face", "bored annoyed", s),
            e("🙄", "rolling eyes", "eyeroll whatever", s),
            e("😬", "grimacing face", "awkward cringe", s),
            e("😮‍💨", "exhaling face", "sigh relief tired", s),
            e("🤥", "lying face", "pinocchio lie", s),
            e("😌", "relieved face", "peace calm", s),
            e("😔", "pensive face", "sad sorry low", s),
            e("😪", "sleepy face", "tired nap", s),
            e("🤤", "drooling face", "yum hungry", s),
            e("😴", "sleeping face", "zzz sleep bed", s),
            e("😷", "medical mask", "sick covid health", s),
            e("🤒", "thermometer face", "fever sick ill", s),
            e("🤕", "bandage head", "hurt injured", s),
            e("🤢", "nauseated", "sick gross green", s),
            e("🤮", "vomiting", "sick gross puke", s),
            e("🤧", "sneezing face", "cold tissue", s),
            e("🥵", "hot face", "heat sweat summer", s),
            e("🥶", "cold face", "freezing winter ice", s),
            e("🥴", "woozy face", "dizzy drunk", s),
            e("😵", "knocked out", "dizzy dead shocked", s),
            e("🤯", "exploding head", "mind blown shock", s),
            e("🤠", "cowboy hat", "western yeehaw", s),
            e("🥳", "partying face", "party birthday celebrate", s),
            e("🥸", "disguised face", "glasses mustache", s),
            e("😎", "sunglasses cool", "cool chill shades", s),
            e("🤓", "nerd face", "geek smart glasses", s),
            e("🧐", "monocle face", "inspect curious", s),
            e("😕", "confused face", "unsure hmm", s),
            e("🫤", "diagonal mouth", "meh unsure", s),
            e("😟", "worried face", "anxious concern", s),
            e("🙁", "slightly frowning", "sad down", s),
            e("😮", "open mouth", "oh wow surprise", s),
            e("😯", "hushed face", "surprise quiet", s),
            e("😲", "astonished face", "shock wow", s),
            e("😳", "flushed face", "blush embarrassed", s),
            e("🥺", "pleading eyes", "please puppy cute", s),
            e("🥹", "holding back tears", "touched proud cute", s),
            e("😦", "frowning open mouth", "shock worry", s),
            e("😨", "fearful face", "scared afraid", s),
            e("😰", "anxious sweat", "nervous panic", s),
            e("😥", "sad relieved", "phew disappointed", s),
            e("😢", "crying face", "sad tear cry", s),
            e("😭", "loudly crying", "sob tears sad", s),
            e("😱", "screaming fear", "omg shock horror", s),
            e("😖", "confounded", "frustrated stressed", s),
            e("😣", "persevering", "struggle endure", s),
            e("😞", "disappointed", "sad down", s),
            e("😓", "downcast sweat", "tired hard work", s),
            e("😩", "weary face", "exhausted tired", s),
            e("😫", "tired face", "whine exhausted", s),
            e("🥱", "yawning face", "sleepy bored", s),
            e("😤", "steam nose", "proud angry huff", s),
            e("😡", "pouting angry", "mad rage furious", s),
            e("😠", "angry face", "mad upset", s),
            e("🤬", "cursing symbols", "swear angry", s),
            e("😈", "smiling horns", "devil mischievous", s),
            e("💀", "skull", "dead lol skeleton", s),
            e("☠️", "skull crossbones", "danger pirate", s),
            e("💩", "pile of poo", "poop funny", s),
            e("🤡", "clown face", "funny silly", s),
            e("👻", "ghost", "boo spooky halloween", s),
            e("👽", "alien", "ufo space", s),
            e("🤖", "robot", "bot tech ai", s),
        ))

        // People & Gestures
        val p = EmojiCategory.PEOPLE
        addAll(listOf(
            e("👋", "waving hand", "hi bye hello wave", p, true),
            e("🤚", "raised back hand", "stop back", p, true),
            e("🖐️", "hand splayed", "five stop", p, true),
            e("✋", "raised hand", "stop high five", p, true),
            e("🖖", "vulcan salute", "spock trek", p, true),
            e("👌", "ok hand", "okay perfect nice", p, true),
            e("🤌", "pinched fingers", "italian gesture", p, true),
            e("🤏", "pinching hand", "small tiny little", p, true),
            e("✌️", "victory hand", "peace two", p, true),
            e("🤞", "crossed fingers", "luck hope", p, true),
            e("🫰", "finger heart", "love korean", p, true),
            e("🤟", "love you gesture", "ily rock", p, true),
            e("🤘", "sign of horns", "rock metal", p, true),
            e("🤙", "call me hand", "shaka phone", p, true),
            e("👈", "pointing left", "left direction", p, true),
            e("👉", "pointing right", "right direction", p, true),
            e("👆", "pointing up", "up direction", p, true),
            e("👇", "pointing down", "down direction", p, true),
            e("☝️", "index up", "one point", p, true),
            e("👍", "thumbs up", "yes good like ok", p, true),
            e("👎", "thumbs down", "no bad dislike", p, true),
            e("✊", "raised fist", "power punch", p, true),
            e("👊", "oncoming fist", "bump punch", p, true),
            e("👏", "clapping hands", "bravo applause", p, true),
            e("🙌", "raising hands", "hooray praise", p, true),
            e("🫶", "heart hands", "love care", p, true),
            e("👐", "open hands", "hug open", p, true),
            e("🤲", "palms up", "prayer request", p, true),
            e("🤝", "handshake", "deal agree", p, true),
            e("🙏", "folded hands", "please thanks namaste", p, true),
            e("✍️", "writing hand", "write note sign", p, true),
            e("💅", "nail polish", "style sass", p, true),
            e("💪", "flexed biceps", "strong gym muscle", p, true),
            e("👀", "eyes", "look see watch", p),
            e("👁️", "eye", "see look", p),
            e("🧠", "brain", "smart think mind", p),
            e("👤", "bust silhouette", "user person", p),
            e("👥", "busts silhouette", "group team people", p),
            e("🧑", "person", "adult human", p, true),
            e("👨", "man", "male guy", p, true),
            e("👩", "woman", "female lady", p, true),
            e("👶", "baby", "child infant", p, true),
            e("👨‍💻", "technologist man", "code dev laptop", p, true),
            e("👩‍💻", "technologist woman", "code dev laptop", p, true),
            e("🧑‍🎓", "student", "school study", p, true),
            e("🧑‍🍳", "cook", "chef kitchen", p, true),
            e("🧑‍🎤", "singer", "music mic", p, true),
            e("🚶", "person walking", "walk step", p, true),
            e("🏃", "person running", "run fast", p, true),
            e("💃", "woman dancing", "dance party", p, true),
            e("🕺", "man dancing", "dance disco", p, true),
            e("🫂", "people hugging", "hug comfort", p),
        ))

        // Animals
        val a = EmojiCategory.ANIMALS
        addAll(listOf(
            e("🐶", "dog face", "puppy pet woof", a),
            e("🐱", "cat face", "kitty meow pet", a),
            e("🐭", "mouse face", "rat tiny", a),
            e("🐹", "hamster", "cute pet", a),
            e("🐰", "rabbit face", "bunny hop", a),
            e("🦊", "fox", "clever wild", a),
            e("🐻", "bear", "grizzly woods", a),
            e("🐼", "panda", "bamboo cute", a),
            e("🐻‍❄️", "polar bear", "snow arctic", a),
            e("🐨", "koala", "australia cute", a),
            e("🐯", "tiger face", "wild stripe", a),
            e("🦁", "lion", "king jungle", a),
            e("🐮", "cow face", "moo farm", a),
            e("🐷", "pig face", "oink farm", a),
            e("🐸", "frog", "ribbit green", a),
            e("🐵", "monkey face", "ape silly", a),
            e("🙈", "see no evil", "monkey shy", a),
            e("🙉", "hear no evil", "monkey quiet", a),
            e("🙊", "speak no evil", "monkey oops", a),
            e("🐔", "chicken", "farm bird", a),
            e("🐧", "penguin", "ice cold bird", a),
            e("🐦", "bird", "fly tweet", a),
            e("🦆", "duck", "quack pond", a),
            e("🦅", "eagle", "fly sky", a),
            e("🦉", "owl", "night wise", a),
            e("🦇", "bat", "night cave", a),
            e("🐺", "wolf", "howl wild", a),
            e("🐴", "horse face", "ride stable", a),
            e("🦄", "unicorn", "magic rainbow", a),
            e("🐝", "honeybee", "bee buzz honey", a),
            e("🦋", "butterfly", "wings nature", a),
            e("🐌", "snail", "slow shell", a),
            e("🐞", "lady beetle", "bug luck", a),
            e("🐢", "turtle", "slow shell", a),
            e("🐍", "snake", "reptile hiss", a),
            e("🦎", "lizard", "gecko green", a),
            e("🐙", "octopus", "sea ocean", a),
            e("🦀", "crab", "beach shell", a),
            e("🐠", "tropical fish", "sea swim", a),
            e("🐬", "dolphin", "ocean smart", a),
            e("🐳", "spouting whale", "ocean sea", a),
            e("🦈", "shark", "fin ocean", a),
            e("🐘", "elephant", "big trunk", a),
            e("🦒", "giraffe", "tall neck", a),
            e("🦓", "zebra", "stripes safari", a),
            e("🦘", "kangaroo", "jump australia", a),
            e("🦌", "deer", "forest antlers", a),
            e("🐾", "paw prints", "pet tracks", a),
        ))

        // Nature
        val n = EmojiCategory.NATURE
        addAll(listOf(
            e("🌸", "cherry blossom", "flower spring pink", n),
            e("🌹", "rose", "flower love red", n),
            e("🌺", "hibiscus", "tropical flower", n),
            e("🌻", "sunflower", "yellow sun flower", n),
            e("🌼", "blossom", "daisy flower", n),
            e("🌷", "tulip", "spring flower", n),
            e("🌱", "seedling", "plant grow sprout", n),
            e("🪴", "potted plant", "indoor green", n),
            e("🌲", "evergreen tree", "pine forest", n),
            e("🌳", "deciduous tree", "park shade", n),
            e("🌴", "palm tree", "beach tropical", n),
            e("🌵", "cactus", "desert plant", n),
            e("🍀", "four leaf clover", "luck irish", n),
            e("🍁", "maple leaf", "autumn fall", n),
            e("🍂", "fallen leaf", "autumn orange", n),
            e("🍃", "leaf fluttering", "wind nature", n),
            e("☀️", "sun", "sunny bright warm", n),
            e("🌤️", "sun small cloud", "partly sunny", n),
            e("⛅", "sun behind cloud", "weather", n),
            e("☁️", "cloud", "sky overcast", n),
            e("🌧️", "rain cloud", "rain weather", n),
            e("⛈️", "thunderstorm", "storm lightning", n),
            e("⚡", "high voltage", "lightning bolt fast", n),
            e("❄️", "snowflake", "winter cold snow", n),
            e("🌈", "rainbow", "color sky", n),
            e("🌊", "water wave", "ocean surf", n),
            e("💧", "droplet", "water tear", n),
            e("🔥", "fire", "hot flame lit", n),
            e("🌙", "crescent moon", "night sleep", n),
            e("⭐", "star", "favorite rate", n),
            e("🌟", "glowing star", "sparkle shine", n),
            e("✨", "sparkles", "magic clean shine", n),
            e("🌍", "globe europe africa", "earth world", n),
            e("🌎", "globe americas", "earth world", n),
            e("🌏", "globe asia australia", "earth world", n),
            e("⛰️", "mountain", "peak hike nepal", n),
            e("🏔️", "snow mountain", "everest himalaya", n),
            e("🌋", "volcano", "lava mountain", n),
        ))

        // Food
        val f = EmojiCategory.FOOD
        addAll(listOf(
            e("🍎", "red apple", "fruit healthy", f),
            e("🍐", "pear", "fruit green", f),
            e("🍊", "tangerine", "orange citrus", f),
            e("🍋", "lemon", "sour yellow", f),
            e("🍌", "banana", "fruit yellow", f),
            e("🍉", "watermelon", "summer fruit", f),
            e("🍇", "grapes", "fruit purple", f),
            e("🍓", "strawberry", "berry red", f),
            e("🫐", "blueberries", "berry blue", f),
            e("🍒", "cherries", "red fruit", f),
            e("🍑", "peach", "fruit sweet", f),
            e("🥭", "mango", "tropical fruit", f),
            e("🍍", "pineapple", "tropical yellow", f),
            e("🥥", "coconut", "tropical white", f),
            e("🥑", "avocado", "green toast", f),
            e("🍅", "tomato", "red veggie", f),
            e("🥕", "carrot", "orange veggie", f),
            e("🌽", "corn", "yellow cob", f),
            e("🌶️", "hot pepper", "spicy chili", f),
            e("🥔", "potato", "fries veggie", f),
            e("🍞", "bread", "loaf toast", f),
            e("🥐", "croissant", "bakery french", f),
            e("🧀", "cheese wedge", "dairy yellow", f),
            e("🥚", "egg", "breakfast", f),
            e("🥞", "pancakes", "breakfast syrup", f),
            e("🍕", "pizza", "slice cheese", f),
            e("🍔", "hamburger", "burger fast food", f),
            e("🍟", "french fries", "potato snack", f),
            e("🌭", "hot dog", "sausage snack", f),
            e("🥪", "sandwich", "lunch bread", f),
            e("🌮", "taco", "mexican food", f),
            e("🌯", "burrito", "wrap food", f),
            e("🥗", "green salad", "healthy bowl", f),
            e("🍜", "steaming bowl", "ramen noodles soup", f),
            e("🍝", "spaghetti", "pasta italian", f),
            e("🍛", "curry rice", "indian nepali food", f),
            e("🍲", "pot of food", "stew soup", f),
            e("🥟", "dumpling", "momo food", f),
            e("🍣", "sushi", "japanese fish", f),
            e("🍱", "bento box", "lunch box", f),
            e("🍚", "cooked rice", "bowl grain", f),
            e("🍰", "shortcake", "cake dessert", f),
            e("🎂", "birthday cake", "party candles", f),
            e("🍪", "cookie", "sweet biscuit", f),
            e("🍫", "chocolate bar", "sweet candy", f),
            e("🍩", "doughnut", "donut sweet", f),
            e("🍦", "soft ice cream", "cone cold", f),
            e("🍿", "popcorn", "movie snack", f),
        ))

        // Drinks
        val dr = EmojiCategory.DRINKS
        addAll(listOf(
            e("☕", "hot beverage", "coffee tea chai", dr),
            e("🍵", "teacup", "green tea matcha", dr),
            e("🫖", "teapot", "tea brew", dr),
            e("🧋", "bubble tea", "boba milk tea", dr),
            e("🥛", "glass of milk", "dairy drink", dr),
            e("🧃", "beverage box", "juice drink", dr),
            e("🥤", "cup with straw", "soda cold", dr),
            e("🧊", "ice cube", "cold chill", dr),
            e("🧉", "mate", "herbal tea", dr),
            e("🍺", "beer mug", "cheers pub", dr),
            e("🍻", "clinking beer mugs", "cheers toast", dr),
            e("🍷", "wine glass", "red drink", dr),
            e("🥂", "clinking glasses", "champagne toast", dr),
            e("🍸", "cocktail glass", "martini bar", dr),
            e("🍹", "tropical drink", "beach juice", dr),
            e("🥃", "tumbler glass", "whiskey drink", dr),
            e("🍾", "bottle popping", "celebrate champagne", dr),
            e("🫗", "pouring liquid", "water pour", dr),
        ))

        // Travel
        val tr = EmojiCategory.TRAVEL
        addAll(listOf(
            e("✈️", "airplane", "flight travel sky", tr),
            e("🛫", "airplane departure", "takeoff flight", tr),
            e("🛬", "airplane arrival", "landing flight", tr),
            e("🚀", "rocket", "launch space fast", tr),
            e("🛸", "flying saucer", "ufo space", tr),
            e("🚁", "helicopter", "chopper fly", tr),
            e("🚗", "automobile", "car drive", tr),
            e("🚕", "taxi", "cab ride", tr),
            e("🚙", "suv", "car trip", tr),
            e("🚌", "bus", "transit ride", tr),
            e("🚑", "ambulance", "medical emergency", tr),
            e("🚒", "fire engine", "emergency truck", tr),
            e("🚓", "police car", "siren law", tr),
            e("🚚", "delivery truck", "shipping cargo", tr),
            e("🛵", "motor scooter", "scooty ride", tr),
            e("🏍️", "motorcycle", "bike speed", tr),
            e("🚲", "bicycle", "bike cycle", tr),
            e("🚆", "train", "rail travel", tr),
            e("🚇", "metro", "subway transit", tr),
            e("🚢", "ship", "cruise ocean", tr),
            e("⛵", "sailboat", "wind sea", tr),
            e("🗺️", "world map", "travel guide", tr),
            e("🧭", "compass", "direction north", tr),
            e("🧳", "luggage", "suitcase trip", tr),
            e("⛽", "fuel pump", "gas petrol", tr),
            e("🚦", "traffic light", "stop go", tr),
        ))

        // Places
        val pl = EmojiCategory.PLACES
        addAll(listOf(
            e("🏠", "house", "home building", pl),
            e("🏡", "house garden", "home yard", pl),
            e("🏢", "office building", "work tower", pl),
            e("🏣", "post office", "mail building", pl),
            e("🏥", "hospital", "doctor clinic", pl),
            e("🏦", "bank", "money finance", pl),
            e("🏨", "hotel", "stay travel", pl),
            e("🏫", "school", "study class", pl),
            e("🏪", "convenience store", "shop market", pl),
            e("🏛️", "classical building", "museum court", pl),
            e("⛪", "church", "religion", pl),
            e("🕌", "mosque", "religion", pl),
            e("🛕", "hindu temple", "mandir nepal india", pl),
            e("🗼", "tokyo tower", "landmark", pl),
            e("🗽", "statue of liberty", "landmark nyc", pl),
            e("🌉", "bridge at night", "city view", pl),
            e("🌆", "cityscape dusk", "skyline evening", pl),
            e("🌃", "night with stars", "city night", pl),
            e("🏕️", "camping", "tent outdoor", pl),
            e("🏖️", "beach umbrella", "vacation sand", pl),
            e("🏜️", "desert", "sand dry", pl),
            e("🏝️", "desert island", "tropical beach", pl),
            e("🏟️", "stadium", "arena game", pl),
            e("📍", "round pushpin", "location map pin", pl),
        ))

        // Activities
        val ac = EmojiCategory.ACTIVITIES
        addAll(listOf(
            e("🎉", "party popper", "celebrate confetti", ac),
            e("🎊", "confetti ball", "party celebrate", ac),
            e("🎈", "balloon", "birthday party", ac),
            e("🎁", "wrapped gift", "present birthday", ac),
            e("🎀", "ribbon", "gift bow", ac),
            e("🎆", "fireworks", "celebrate new year", ac),
            e("🎇", "sparkler", "festival light", ac),
            e("🧨", "firecracker", "festival celebrate", ac),
            e("🎭", "performing arts", "theater drama", ac),
            e("🎨", "artist palette", "paint draw design", ac),
            e("🎬", "clapper board", "movie film action", ac),
            e("🎤", "microphone", "sing karaoke", ac),
            e("🎧", "headphone", "music audio", ac),
            e("🎵", "musical note", "song melody", ac),
            e("🎶", "musical notes", "song music", ac),
            e("🎸", "guitar", "rock music", ac),
            e("🎹", "musical keyboard", "piano keys", ac),
            e("🥁", "drum", "beat music", ac),
            e("🎮", "video game", "controller play", ac),
            e("🕹️", "joystick", "arcade game", ac),
            e("🎲", "game die", "dice luck", ac),
            e("♟️", "chess pawn", "strategy game", ac),
            e("🧩", "puzzle piece", "jigsaw solve", ac),
            e("🎯", "direct hit", "target bullseye", ac),
            e("🎪", "circus tent", "show fun", ac),
            e("🎫", "ticket", "event movie", ac),
        ))

        // Sports
        val sp = EmojiCategory.SPORTS
        addAll(listOf(
            e("⚽", "soccer ball", "football goal", sp),
            e("🏀", "basketball", "hoop ball", sp),
            e("🏈", "american football", "nfl ball", sp),
            e("⚾", "baseball", "bat ball", sp),
            e("🥎", "softball", "ball sport", sp),
            e("🎾", "tennis", "racket ball", sp),
            e("🏐", "volleyball", "net ball", sp),
            e("🏉", "rugby football", "ball sport", sp),
            e("🏏", "cricket game", "bat ball nepal india", sp),
            e("🏑", "field hockey", "stick sport", sp),
            e("🏓", "ping pong", "table tennis", sp),
            e("🏸", "badminton", "shuttle racket", sp),
            e("🥊", "boxing glove", "fight punch", sp),
            e("🥋", "martial arts uniform", "karate judo", sp),
            e("🏋️", "person lifting", "gym weights", sp, true),
            e("🚴", "person biking", "cycling race", sp, true),
            e("🏊", "person swimming", "pool swim", sp, true),
            e("⛷️", "skier", "snow winter", sp),
            e("🏆", "trophy", "winner cup gold", sp),
            e("🥇", "1st place medal", "gold win", sp),
            e("🥈", "2nd place medal", "silver", sp),
            e("🥉", "3rd place medal", "bronze", sp),
            e("🏅", "sports medal", "award win", sp),
            e("⛳", "flag in hole", "golf course", sp),
        ))

        // Objects
        val ob = EmojiCategory.OBJECTS
        addAll(listOf(
            e("📱", "mobile phone", "android smartphone", ob),
            e("📲", "phone arrow", "call mobile", ob),
            e("💻", "laptop", "computer code dev", ob),
            e("🖥️", "desktop computer", "screen pc", ob),
            e("⌨️", "keyboard", "type keys kora", ob),
            e("🖱️", "computer mouse", "click", ob),
            e("🖨️", "printer", "paper print", ob),
            e("📷", "camera", "photo pic", ob),
            e("📸", "camera flash", "photo shot", ob),
            e("🎥", "movie camera", "video record", ob),
            e("📺", "television", "tv screen", ob),
            e("🔋", "battery", "power charge", ob),
            e("🔌", "electric plug", "power cable", ob),
            e("💡", "light bulb", "idea bright", ob),
            e("🔦", "flashlight", "torch light", ob),
            e("🕯️", "candle", "light flame", ob),
            e("⏰", "alarm clock", "time wake", ob),
            e("⌚", "watch", "time wrist", ob),
            e("📅", "calendar", "date schedule", ob),
            e("📌", "pushpin", "pin save note", ob),
            e("📎", "paperclip", "attach clip", ob),
            e("📋", "clipboard", "paste copy list", ob),
            e("📁", "file folder", "files organize", ob),
            e("📂", "open folder", "files", ob),
            e("📄", "page facing up", "doc file", ob),
            e("📝", "memo", "note write edit", ob),
            e("✏️", "pencil", "draw edit write", ob),
            e("🖊️", "pen", "write sign", ob),
            e("📚", "books", "study read library", ob),
            e("📖", "open book", "read story", ob),
            e("🔍", "magnifying glass", "search find zoom", ob),
            e("🔒", "locked", "private secure safe", ob),
            e("🔓", "unlocked", "open access", ob),
            e("🔑", "key", "password unlock", ob),
            e("🛡️", "shield", "privacy protect security", ob),
            e("⚙️", "gear", "settings config", ob),
            e("🛠️", "hammer wrench", "tools fix repair", ob),
            e("🔧", "wrench", "fix adjust", ob),
            e("📦", "package", "box delivery", ob),
            e("📧", "email", "mail message", ob),
            e("💬", "speech balloon", "chat message", ob),
            e("🗑️", "wastebasket", "delete trash remove", ob),
            e("💰", "money bag", "cash wealth", ob),
            e("💳", "credit card", "pay bank", ob),
        ))

        // Symbols
        val sy = EmojiCategory.SYMBOLS
        addAll(listOf(
            e("❤️", "red heart", "love like", sy),
            e("🧡", "orange heart", "love warm", sy),
            e("💛", "yellow heart", "love friendship", sy),
            e("💚", "green heart", "love nature", sy),
            e("💙", "blue heart", "love trust", sy),
            e("💜", "purple heart", "love", sy),
            e("🖤", "black heart", "mono dark love", sy),
            e("🤍", "white heart", "pure clean love", sy),
            e("🤎", "brown heart", "warm love", sy),
            e("💔", "broken heart", "sad breakup", sy),
            e("💕", "two hearts", "love cute", sy),
            e("💖", "sparkling heart", "love shine", sy),
            e("💗", "growing heart", "love", sy),
            e("💯", "hundred points", "100 perfect score", sy),
            e("💢", "anger symbol", "mad comic", sy),
            e("💥", "collision", "boom explosion", sy),
            e("💫", "dizzy", "star swirl", sy),
            e("💦", "sweat droplets", "water drop", sy),
            e("💤", "zzz", "sleep tired", sy),
            e("✅", "check mark button", "done ok yes", sy),
            e("☑️", "check box", "done tick", sy),
            e("✔️", "check mark", "yes ok", sy),
            e("❌", "cross mark", "no wrong close", sy),
            e("❎", "cross button", "no cancel", sy),
            e("➕", "plus", "add math", sy),
            e("➖", "minus", "subtract math", sy),
            e("✖️", "multiply", "times x", sy),
            e("➗", "divide", "math", sy),
            e("♾️", "infinity", "forever loop", sy),
            e("‼️", "double exclamation", "alert urgent", sy),
            e("⁉️", "exclamation question", "what really", sy),
            e("❓", "question mark", "ask help", sy),
            e("❗", "exclamation mark", "warning alert", sy),
            e("⚠️", "warning", "caution alert", sy),
            e("🚫", "prohibited", "block banned no", sy),
            e("♻️", "recycling symbol", "eco green", sy),
            e("🔁", "repeat button", "loop cycle", sy),
            e("🔀", "shuffle tracks", "random", sy),
            e("▶️", "play button", "start video", sy),
            e("⏸️", "pause button", "stop hold", sy),
            e("⏹️", "stop button", "end", sy),
            e("🔔", "bell", "notify alert", sy),
            e("🔕", "bell slash", "mute silent", sy),
            e("🔇", "muted speaker", "silent off", sy),
            e("🔊", "speaker high", "volume loud", sy),
            e("⬆️", "up arrow", "north up", sy),
            e("⬇️", "down arrow", "south down", sy),
            e("⬅️", "left arrow", "west left", sy),
            e("➡️", "right arrow", "east right", sy),
            e("©️", "copyright", "legal copy", sy),
            e("®️", "registered", "brand tm", sy),
            e("™️", "trade mark", "tm brand", sy),
        ))

        // Flags
        val fl = EmojiCategory.FLAGS
        addAll(listOf(
            e("🏳️", "white flag", "surrender peace", fl),
            e("🏴", "black flag", "flag dark", fl),
            e("🏁", "chequered flag", "finish race", fl),
            e("🚩", "triangular flag", "red flag alert", fl),
            e("🇳🇵", "nepal flag", "np kathmandu himalaya", fl),
            e("🇮🇳", "india flag", "in delhi bharat", fl),
            e("🇺🇸", "united states flag", "us usa america", fl),
            e("🇬🇧", "united kingdom flag", "uk britain london", fl),
            e("🇨🇦", "canada flag", "ca maple", fl),
            e("🇦🇺", "australia flag", "au aussie", fl),
            e("🇯🇵", "japan flag", "jp tokyo", fl),
            e("🇰🇷", "south korea flag", "kr seoul", fl),
            e("🇨🇳", "china flag", "cn beijing", fl),
            e("🇩🇪", "germany flag", "de berlin", fl),
            e("🇫🇷", "france flag", "fr paris", fl),
            e("🇮🇹", "italy flag", "it rome", fl),
            e("🇪🇸", "spain flag", "es madrid", fl),
            e("🇧🇷", "brazil flag", "br rio", fl),
            e("🇲🇽", "mexico flag", "mx", fl),
            e("🇦🇪", "uae flag", "dubai emirates", fl),
            e("🇸🇬", "singapore flag", "sg", fl),
            e("🇹🇭", "thailand flag", "th bangkok", fl),
            e("🇧🇩", "bangladesh flag", "bd dhaka", fl),
            e("🇱🇰", "sri lanka flag", "lk colombo", fl),
            e("🇵🇰", "pakistan flag", "pk", fl),
            e("🇳🇱", "netherlands flag", "nl dutch", fl),
            e("🇨🇭", "switzerland flag", "ch swiss", fl),
            e("🇸🇪", "sweden flag", "se", fl),
            e("🇳🇴", "norway flag", "no", fl),
            e("🇳🇿", "new zealand flag", "nz kiwi", fl),
            e("🇿🇦", "south africa flag", "za", fl),
            e("🇹🇷", "turkey flag", "tr", fl),
            e("🇪🇺", "european union flag", "eu europe", fl),
        ))

        // Kaomoji
        val km = EmojiCategory.KAOMOJI
        addAll(listOf(
            e("¯\\_(ツ)_/¯", "shrug", "idk whatever shrug", km),
            e("( ͡° ͜ʖ ͡°)", "lenny face", "smirk playful", km),
            e("(╯°□°)╯︵ ┻━┻", "table flip", "angry flip rage", km),
            e("┬─┬ノ( º _ ºノ)", "table back", "calm sorry", km),
            e("(づ｡◕‿‿◕｡)づ", "hug cute", "hug love", km),
            e("(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "sparkle happy", "magic excited", km),
            e("(ง'̀-'́)ง", "fight ready", "punch strong", km),
            e("(•‿•)", "happy simple", "smile cute", km),
            e("(¬_¬)", "side eye", "doubt annoyed", km),
            e("(ಥ﹏ಥ)", "crying", "sad tears", km),
            e("(๑˃ᴗ˂)ﻭ", "cheer", "yay happy", km),
            e("(☞ﾟヮﾟ)☞", "pointing cool", "nice hey", km),
            e("(^_^)/", "wave hi", "hello cute", km),
            e("(>_<)", "oops tight", "cringe shy", km),
            e("(T_T)", "tears cry", "sad", km),
            e("(*^‿^*)", "blush smile", "happy warm", km),
            e("(⊙_⊙)", "shocked eyes", "surprise wow", km),
            e("(-_-) zzz", "sleepy tired", "nap bored", km),
        ))

        // Emoticons
        val em = EmojiCategory.EMOTICONS
        addAll(listOf(
            e(":-)", "smile", "happy ascii", em),
            e(":-D", "big grin", "laugh happy", em),
            e(";-)", "wink", "playful", em),
            e(":-(", "sad", "frown", em),
            e(":-P", "tongue", "silly", em),
            e(":-O", "surprise", "shock", em),
            e(":-/", "unsure", "skeptic", em),
            e("8-)", "cool glasses", "shades", em),
            e(":'-(", "crying", "tear sad", em),
            e("XD", "laugh hard", "lol funny", em),
            e("<3", "heart", "love", em),
            e("</3", "broken heart", "sad", em),
            e(":-*", "kiss", "love", em),
            e("o_O", "confused", "weird", em),
            e("^_^", "happy eyes", "cute smile", em),
            e("v_v", "down", "sad quiet", em),
        ))

        // Special
        val sc = EmojiCategory.SPECIAL
        addAll(listOf(
            e("§", "section sign", "legal doc", sc),
            e("¶", "pilcrow", "paragraph", sc),
            e("•", "bullet", "list dot", sc),
            e("·", "middle dot", "separator", sc),
            e("…", "ellipsis", "dots three", sc),
            e("—", "em dash", "dash long", sc),
            e("–", "en dash", "range dash", sc),
            e("°", "degree", "temp angle", sc),
            e("†", "dagger", "footnote", sc),
            e("‡", "double dagger", "footnote", sc),
            e("‰", "per mille", "percent", sc),
            e("※", "reference mark", "note", sc),
            e("№", "numero sign", "number", sc),
            e("★", "black star", "rate fav", sc),
            e("☆", "white star", "outline", sc),
            e("◆", "black diamond", "shape", sc),
            e("◇", "white diamond", "shape", sc),
            e("▪", "small square", "bullet", sc),
            e("▸", "small triangle", "arrow", sc),
            e("←", "left arrow", "arrow", sc),
            e("→", "right arrow", "arrow", sc),
            e("↑", "up arrow", "arrow", sc),
            e("↓", "down arrow", "arrow", sc),
            e("↔", "left right arrow", "both", sc),
        ))

        // Math
        val ma = EmojiCategory.MATH
        addAll(listOf(
            e("±", "plus minus", "math error", ma),
            e("×", "multiplication", "times math", ma),
            e("÷", "division", "divide math", ma),
            e("≠", "not equal", "math compare", ma),
            e("≈", "almost equal", "approx math", ma),
            e("≡", "identical to", "equiv math", ma),
            e("≤", "less or equal", "compare math", ma),
            e("≥", "greater or equal", "compare math", ma),
            e("√", "square root", "radical math", ma),
            e("∞", "infinity", "forever math", ma),
            e("∑", "summation", "sum sigma", ma),
            e("∏", "product", "pi multiply", ma),
            e("∫", "integral", "calculus", ma),
            e("∂", "partial diff", "calculus", ma),
            e("π", "pi", "circle constant", ma),
            e("θ", "theta", "angle greek", ma),
            e("α", "alpha", "greek math", ma),
            e("β", "beta", "greek math", ma),
            e("Δ", "delta", "change triangle", ma),
            e("μ", "mu", "micro mean", ma),
            e("σ", "sigma", "std dev", ma),
            e("Ω", "omega", "ohm resistance", ma),
            e("½", "one half", "fraction", ma),
            e("¼", "one quarter", "fraction", ma),
            e("¾", "three quarters", "fraction", ma),
            e("²", "squared", "power two", ma),
            e("³", "cubed", "power three", ma),
            e("∈", "element of", "set math", ma),
            e("∅", "empty set", "null math", ma),
            e("∀", "for all", "logic math", ma),
        ))

        // Currency
        val cu = EmojiCategory.CURRENCY
        addAll(listOf(
            e("$", "dollar", "usd money", cu),
            e("€", "euro", "eur money", cu),
            e("£", "pound sterling", "gbp uk money", cu),
            e("¥", "yen yuan", "jpy cny money", cu),
            e("₹", "indian rupee", "inr india money", cu),
            e("रू", "nepali rupee", "npr nepal money", cu),
            e("₩", "korean won", "krw money", cu),
            e("₽", "russian ruble", "rub money", cu),
            e("₺", "turkish lira", "try money", cu),
            e("₱", "philippine peso", "php money", cu),
            e("฿", "thai baht", "thb money", cu),
            e("₫", "vietnamese dong", "vnd money", cu),
            e("₦", "nigerian naira", "ngn money", cu),
            e("₪", "israeli shekel", "ils money", cu),
            e("₵", "ghana cedi", "ghs money", cu),
            e("₴", "ukrainian hryvnia", "uah money", cu),
            e("৳", "bangladeshi taka", "bdt money", cu),
            e("¢", "cent", "coin money", cu),
            e("₿", "bitcoin", "btc crypto", cu),
        ))
    }

    val browseCategories: List<EmojiCategory> = EmojiCategory.entries.toList()

    fun forCategory(category: EmojiCategory): List<EmojiEntry> =
        all.filter { it.category == category }

    fun search(query: String): List<EmojiEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all.filter { it.category == EmojiCategory.SMILEYS }
        return all.filter {
            it.name.contains(q) || it.keywords.contains(q) || it.char == q
        }
    }
}

class EmojiHistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("kora_emoji_history", Context.MODE_PRIVATE)
    private val keyRecent = "recent_list"
    private val keyFavorites = "favorite_set"
    private val keyCounts = "usage_counts"
    private val keySkinTone = "skin_tone"
    private val sep = "\u001F"

    fun getRecent(): List<String> =
        prefs.getString(keyRecent, "")
            ?.split(sep)
            ?.filter { it.isNotEmpty() }
            .orEmpty()

    fun getFavorites(): List<String> =
        prefs.getString(keyFavorites, "")
            ?.split(sep)
            ?.filter { it.isNotEmpty() }
            .orEmpty()

    fun getFrequent(limit: Int = 36): List<String> {
        val raw = prefs.getString(keyCounts, "").orEmpty()
        if (raw.isEmpty()) return emptyList()
        return raw.split(sep)
            .mapNotNull { entry ->
                val idx = entry.lastIndexOf('=')
                if (idx <= 0) return@mapNotNull null
                val glyph = entry.substring(0, idx)
                val count = entry.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
                glyph to count
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    fun getSkinTone(): String = prefs.getString(keySkinTone, "").orEmpty()

    fun setSkinTone(modifier: String) {
        prefs.edit().putString(keySkinTone, modifier).apply()
    }

    fun recordUse(glyph: String) {
        if (glyph.isEmpty()) return
        val recent = getRecent().toMutableList()
        recent.remove(glyph)
        recent.add(0, glyph)
        val trimmed = recent.take(36)

        val counts = mutableMapOf<String, Int>()
        prefs.getString(keyCounts, "").orEmpty().split(sep).forEach { entry ->
            val idx = entry.lastIndexOf('=')
            if (idx > 0) {
                val g = entry.substring(0, idx)
                val c = entry.substring(idx + 1).toIntOrNull() ?: 0
                counts[g] = c
            }
        }
        counts[glyph] = (counts[glyph] ?: 0) + 1
        val serializedCounts = counts.entries
            .sortedByDescending { it.value }
            .take(120)
            .joinToString(sep) { "${it.key}=${it.value}" }

        prefs.edit()
            .putString(keyRecent, trimmed.joinToString(sep))
            .putString(keyCounts, serializedCounts)
            .apply()
    }

    fun toggleFavorite(glyph: String): Boolean {
        val favs = getFavorites().toMutableList()
        val added = if (favs.contains(glyph)) {
            favs.remove(glyph)
            false
        } else {
            favs.add(0, glyph)
            true
        }
        prefs.edit().putString(keyFavorites, favs.take(60).joinToString(sep)).apply()
        return added
    }

    fun isFavorite(glyph: String): Boolean = getFavorites().contains(glyph)

    fun clearHistory() {
        prefs.edit()
            .remove(keyRecent)
            .remove(keyCounts)
            .apply()
    }
}
