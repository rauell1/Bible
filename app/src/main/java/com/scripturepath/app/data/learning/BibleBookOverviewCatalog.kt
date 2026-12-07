package com.scripturepath.app.data.learning

data class BookOverview(
    val bookName: String,
    val category: String,
    val bigIdea: String,
    val keyVerseRef: String
)

object BibleBookOverviewCatalog {
    val all: List<BookOverview> = listOf(
        // Old Testament (39)
        BookOverview("Genesis", "Law", "God creates the world and begins His covenant family through Abraham, Isaac, Jacob, and Joseph.", "Genesis 1:1"),
        BookOverview("Exodus", "Law", "God rescues Israel from slavery in Egypt, parts the Red Sea, and gives His Law at Mount Sinai.", "Exodus 14:14"),
        BookOverview("Leviticus", "Law", "God teaches His people how to worship Him with holiness, fairness, and love for their neighbors.", "Leviticus 19:18"),
        BookOverview("Numbers", "Law", "Israel journeys through the wilderness for forty years while learning to trust God's faithful guidance.", "Numbers 6:24"),
        BookOverview("Deuteronomy", "Law", "Moses reminds a new generation to love God wholeheartedly before entering the Promised Land.", "Deuteronomy 6:5"),
        BookOverview("Joshua", "History", "Joshua leads Israel across the Jordan River and into the Promised Land with courage and obedience.", "Joshua 1:9"),
        BookOverview("Judges", "History", "When Israel drifts from God, He raises brave leaders like Deborah, Gideon, and Samson to rescue them.", "Judges 2:18"),
        BookOverview("Ruth", "History", "Loyal kindness unites Ruth and Naomi, and God provides a generous redeemer named Boaz.", "Ruth 1:16"),
        BookOverview("1 Samuel", "History", "Samuel guides Israel from judges to kings, anointing Saul and then young shepherd David.", "1 Samuel 16:7"),
        BookOverview("2 Samuel", "History", "David unites Israel as king, receives God's eternal royal promise, and learns humble repentance.", "2 Samuel 7:16"),
        BookOverview("1 Kings", "History", "Solomon builds God's Temple in wisdom, the kingdom divides, and Elijah stands boldly for God.", "1 Kings 18:39"),
        BookOverview("2 Kings", "History", "Elisha continues God's miracles while the northern and southern kingdoms are warned before exile.", "2 Kings 6:16"),
        BookOverview("1 Chronicles", "History", "A fresh retelling of Israel's family tree and King David's preparations for joyful Temple worship.", "1 Chronicles 16:34"),
        BookOverview("2 Chronicles", "History", "Follows Solomon's Temple and the kings of Judah, showing how humble prayer brings renewal.", "2 Chronicles 7:14"),
        BookOverview("Ezra", "History", "Returning exiles rebuild the Temple in Jerusalem and rediscover the joy of God's written word.", "Ezra 7:10"),
        BookOverview("Nehemiah", "History", "Nehemiah prays, plans, and unites families to rebuild Jerusalem's broken walls in fifty-two days.", "Nehemiah 8:10"),
        BookOverview("Esther", "History", "God works quietly behind the scenes as brave Queen Esther risks her life to save her people.", "Esther 4:14"),
        BookOverview("Job", "Poetry & Wisdom", "Through deep suffering, Job asks honest questions, holds on to God, and sees God's vast wisdom.", "Job 19:25"),
        BookOverview("Psalms", "Poetry & Wisdom", "Israel's songbook of 150 honest prayers covering praise, gratitude, fear, sorrow, and trust in God.", "Psalm 23:1"),
        BookOverview("Proverbs", "Poetry & Wisdom", "Practical, bite-sized wisdom for everyday choices, kind speech, hard work, and faithful living.", "Proverbs 3:5"),
        BookOverview("Ecclesiastes", "Poetry & Wisdom", "A thoughtful look at life's seasons concluding that true meaning comes from fearing and loving God.", "Ecclesiastes 3:1"),
        BookOverview("Song of Solomon", "Poetry & Wisdom", "A poetic celebration of faithful, joyful love between a bride and groom as a gift from God.", "Song of Solomon 8:7"),
        BookOverview("Isaiah", "Major Prophets", "Calls Judah back to justice and gives the clearest Old Testament prophecies of Jesus the Messiah.", "Isaiah 40:31"),
        BookOverview("Jeremiah", "Major Prophets", "The weeping prophet warns Jerusalem faithfully and promises a New Covenant written on the heart.", "Jeremiah 29:11"),
        BookOverview("Lamentations", "Major Prophets", "Heartfelt poems of grief over Jerusalem's fall that anchor hope in God's mercies new every morning.", "Lamentations 3:22"),
        BookOverview("Ezekiel", "Major Prophets", "From exile in Babylon, Ezekiel sees God's glory and a valley of dry bones brought back to life.", "Ezekiel 36:26"),
        BookOverview("Daniel", "Major Prophets", "Daniel and his friends stay faithful in Babylon, showing that God's kingdom outlasts every empire.", "Daniel 6:22"),
        BookOverview("Hosea", "Minor Prophets", "Pictures God's faithful, relentless love pursuing His people even when they wander far away.", "Hosea 6:6"),
        BookOverview("Joel", "Minor Prophets", "Calls people to wholehearted repentance and promises the outpouring of God's Holy Spirit on all.", "Joel 2:28"),
        BookOverview("Amos", "Minor Prophets", "A shepherd prophet calls for real justice and fairness toward the poor alongside true worship.", "Amos 5:24"),
        BookOverview("Obadiah", "Minor Prophets", "A short warning against pride and cruelty, affirming that God defends the oppressed.", "Obadiah 1:15"),
        BookOverview("Jonah", "Minor Prophets", "A runaway prophet inside a great fish discovers that God's compassion extends even to Nineveh.", "Jonah 2:9"),
        BookOverview("Micah", "Minor Prophets", "Foretells Bethlehem as the Messiah's birthplace and sums up God's call: justice, mercy, humility.", "Micah 6:8"),
        BookOverview("Nahum", "Minor Prophets", "Comforts oppressed people with the assurance that God is a refuge in times of trouble.", "Nahum 1:7"),
        BookOverview("Habakkuk", "Minor Prophets", "A prophet asks God hard questions about injustice and learns to rejoice in God even in scarcity.", "Habakkuk 3:18"),
        BookOverview("Zephaniah", "Minor Prophets", "Warns against turning from God and paints a tender picture of God singing with joy over His people.", "Zephaniah 3:17"),
        BookOverview("Haggai", "Minor Prophets", "Encourages returning exiles to put God first and finish rebuilding His house with courage.", "Haggai 2:4"),
        BookOverview("Zechariah", "Minor Prophets", "Offers hopeful visions of renewal and foretells the humble King riding into Jerusalem on a donkey.", "Zechariah 4:6"),
        BookOverview("Malachi", "Minor Prophets", "The final Old Testament book calls for wholehearted devotion and promises the coming messenger.", "Malachi 3:10"),
        // New Testament (27)
        BookOverview("Matthew", "Gospels", "Presents Jesus as the promised King and Messiah, featuring the Sermon on the Mount and Great Commission.", "Matthew 28:19"),
        BookOverview("Mark", "Gospels", "A fast-moving, vivid account of Jesus the Servant who heals, teaches, and gives His life as a ransom.", "Mark 10:45"),
        BookOverview("Luke", "Gospels", "A careful, compassionate story of Jesus welcoming the poor, outsiders, and lost people everywhere.", "Luke 19:10"),
        BookOverview("John", "Gospels", "Seven miraculous signs and deep conversations revealing Jesus as the Son of God who gives eternal life.", "John 3:16"),
        BookOverview("Acts", "Church History", "The Holy Spirit empowers Peter, Stephen, Barnabas, and Paul to carry Jesus' good news to the nations.", "Acts 1:8"),
        BookOverview("Romans", "Paul's Letters", "Paul's clearest explanation of God's grace, forgiveness by faith, and unstoppable love in Christ.", "Romans 8:28"),
        BookOverview("1 Corinthians", "Paul's Letters", "Practical guidance for church unity, spiritual gifts, the resurrection, and the beauty of true love.", "1 Corinthians 13:4"),
        BookOverview("2 Corinthians", "Paul's Letters", "Shows how God's comfort and strength shine brightest right in the middle of human weakness.", "2 Corinthians 12:9"),
        BookOverview("Galatians", "Paul's Letters", "Celebrates freedom in Christ through faith and lists the fruit of the Spirit: love, joy, and peace.", "Galatians 5:22"),
        BookOverview("Ephesians", "Paul's Letters", "Reveals our rich identity in Christ, unity as one family, and how to put on the full armor of God.", "Ephesians 2:8"),
        BookOverview("Philippians", "Paul's Letters", "Written from prison, Paul overflows with joy, gratitude, humility, and peace that guards the heart.", "Philippians 4:13"),
        BookOverview("Colossians", "Paul's Letters", "Magnifies Jesus as supreme over all creation and calls believers to live with compassion and thanks.", "Colossians 3:23"),
        BookOverview("1 Thessalonians", "Paul's Letters", "Encourages young believers to stay hopeful, love one another, and look forward to Jesus' return.", "1 Thessalonians 5:16"),
        BookOverview("2 Thessalonians", "Paul's Letters", "Steadies the church during hardship with encouragement to keep working faithfully and never grow weary.", "2 Thessalonians 3:13"),
        BookOverview("1 Timothy", "Paul's Letters", "Paul mentors young pastor Timothy on sound teaching, caring for families, and leading by example.", "1 Timothy 4:12"),
        BookOverview("2 Timothy", "Paul's Letters", "Paul's final heartfelt letter urging Timothy to be brave, guard the gospel, and treasure Scripture.", "2 Timothy 1:7"),
        BookOverview("Titus", "Paul's Letters", "Guides Titus in organizing healthy churches on Crete that shine through integrity and good deeds.", "Titus 3:5"),
        BookOverview("Philemon", "Paul's Letters", "A short, tender plea from Paul asking Philemon to welcome his runaway servant Onesimus as a brother.", "Philemon 1:16"),
        BookOverview("Hebrews", "General Letters", "Shows how Jesus fulfills the Old Testament and cheers believers on with the Hall of Faith.", "Hebrews 12:1"),
        BookOverview("James", "General Letters", "Straightforward, practical wisdom showing that real faith acts in kindness, patience, and gentle words.", "James 1:22"),
        BookOverview("1 Peter", "General Letters", "Strengthens believers facing hardship with living hope in Jesus and a call to gentle courage.", "1 Peter 5:7"),
        BookOverview("2 Peter", "General Letters", "Urges Christians to keep growing in grace and knowledge while trusting God's patient promises.", "2 Peter 3:9"),
        BookOverview("1 John", "General Letters", "Assures believers of God's love and reminds us that knowing God always shows up in loving others.", "1 John 4:19"),
        BookOverview("2 John", "General Letters", "A brief letter encouraging believers to keep walking side by side in both truth and love.", "2 John 1:6"),
        BookOverview("3 John", "General Letters", "Praises Gaius for generous hospitality toward traveling teachers and urges imitating what is good.", "3 John 1:11"),
        BookOverview("Jude", "General Letters", "A brief call to stay grounded in faith, show mercy to doubters, and trust God who keeps us from falling.", "Jude 1:24"),
        BookOverview("Revelation", "Prophecy", "John's glorious vision of Jesus' victory and a new heaven and earth where God wipes away every tear.", "Revelation 21:4")
    )

    private val byName: Map<String, BookOverview> by lazy {
        all.associateBy { it.bookName.lowercase() }
    }

    fun forBook(bookName: String): BookOverview? = byName[bookName.trim().lowercase()]
}
