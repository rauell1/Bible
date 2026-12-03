package com.scripturepath.app.data.learning

internal object OldTestamentLearningData {
    val packs: List<HeroLearningPack> = listOf(
        // 1: Adam & Eve
        HeroLearningPack(
            characterId = 1,
            memoryVerseRef = "Genesis 1:27",
            memoryVerseText = "God created man in his own image. In God's image he created him; male and female he created them.",
            connectedHeroIds = listOf(27, 2, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "Which tree in the Garden of Eden were Adam and Eve forbidden to eat from?",
                    options = listOf(
                        "The tree of life",
                        "The tree of the knowledge of good and evil",
                        "The fig tree by the river",
                        "The cedar tree of Eden"
                    ),
                    correctIndex = 1,
                    explanation = "In Genesis 2:16-17, God permitted Adam to eat from every tree except the tree of the knowledge of good and evil."
                ),
                QuizQuestion(
                    question = "What promise did God speak in Genesis 3:15 after the fall?",
                    options = listOf(
                        "The garden gates would reopen in seven years",
                        "The serpent would lose its voice forever",
                        "The offspring of the woman would crush the serpent's head",
                        "Adam and Eve would never experience sorrow"
                    ),
                    correctIndex = 2,
                    explanation = "Genesis 3:15 records the first promise of redemption, that the woman's offspring would bruise the serpent's head."
                ),
                QuizQuestion(
                    question = "How did God clothe Adam and Eve before sending them out of Eden?",
                    options = listOf(
                        "With garments of skin",
                        "With woven linen robes",
                        "With fig leaf tunics",
                        "With cloaks of wool"
                    ),
                    correctIndex = 0,
                    explanation = "Genesis 3:21 states that the Lord God made garments of skins for Adam and his wife and clothed them."
                )
            )
        ),

        // 27: Cain & Abel
        HeroLearningPack(
            characterId = 27,
            memoryVerseRef = "Genesis 4:7",
            memoryVerseText = "If you do well, won't it be lifted up? If you don't do well, sin crouches at the door. Its desire is for you, but you are to rule over it.",
            connectedHeroIds = listOf(1, 2, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "What offering did Abel bring to the Lord?",
                    options = listOf(
                        "The firstborn of his flock and their fat portions",
                        "The first sheaf of his wheat harvest",
                        "Olive oil and unleavened bread",
                        "Gold and silver from the hills"
                    ),
                    correctIndex = 0,
                    explanation = "In Genesis 4:4, Abel brought some of the firstborn of his flock and of their fat, and the Lord respected Abel and his offering."
                ),
                QuizQuestion(
                    question = "How did Cain respond when God asked him where Abel was?",
                    options = listOf(
                        "He confessed immediately and wept",
                        "He said Abel had gone to tend the sheep",
                        "He asked, 'Am I my brother's keeper?'",
                        "He remained completely silent"
                    ),
                    correctIndex = 2,
                    explanation = "In Genesis 4:9, Cain denied knowing where Abel was and asked, 'Am I my brother's keeper?'"
                ),
                QuizQuestion(
                    question = "What did God place on Cain as he went out to live as a wanderer?",
                    options = listOf(
                        "A bronze staff",
                        "A protective mark so no one would kill him",
                        "A crown of ashes",
                        "A chain of iron"
                    ),
                    correctIndex = 1,
                    explanation = "Genesis 4:15 explains that the Lord appointed a sign or mark for Cain so that anyone finding him would not strike him."
                )
            )
        ),

        // 2: Noah
        HeroLearningPack(
            characterId = 2,
            memoryVerseRef = "Genesis 6:8-9",
            memoryVerseText = "But Noah found favor in Yahweh's eyes. Noah was a righteous man, blameless among the people of his time. Noah walked with God.",
            connectedHeroIds = listOf(1, 3, 24),
            quiz = listOf(
                QuizQuestion(
                    question = "What kind of wood did God instruct Noah to use in building the ark?",
                    options = listOf(
                        "Acacia wood",
                        "Cedar of Lebanon",
                        "Gopher wood",
                        "Olive wood"
                    ),
                    correctIndex = 2,
                    explanation = "Genesis 6:14 records God's command to Noah to make an ark of gopher wood and coat it inside and out with pitch."
                ),
                QuizQuestion(
                    question = "What did the dove bring back to Noah to show the floodwaters were receding?",
                    options = listOf(
                        "A fresh olive leaf",
                        "A stalk of barley",
                        "A sprig of fig",
                        "A dry cedar twig"
                    ),
                    correctIndex = 0,
                    explanation = "In Genesis 8:11, the dove returned in the evening with a freshly plucked olive leaf in her mouth."
                ),
                QuizQuestion(
                    question = "What sign did God establish for His covenant never to destroy the earth by flood again?",
                    options = listOf(
                        "A pillar of cloud",
                        "A rainbow in the clouds",
                        "A bright morning star",
                        "An altar of twelve stones"
                    ),
                    correctIndex = 1,
                    explanation = "Genesis 9:12-13 states that God set His rainbow in the cloud as the sign of His covenant with the earth."
                )
            )
        ),

        // 3: Abraham
        HeroLearningPack(
            characterId = 3,
            memoryVerseRef = "Genesis 15:6",
            memoryVerseText = "He believed in Yahweh, who credited it to him for righteousness.",
            connectedHeroIds = listOf(28, 4, 5, 25),
            quiz = listOf(
                QuizQuestion(
                    question = "From which homeland did God call Abraham to set out by faith?",
                    options = listOf(
                        "Egypt",
                        "Ur of the Chaldeans",
                        "Midian",
                        "Damascus"
                    ),
                    correctIndex = 1,
                    explanation = "Genesis 11:31 and 12:1-4 trace Abraham's journey from Ur of the Chaldeans and Haran to the land of Canaan."
                ),
                QuizQuestion(
                    question = "To what did God compare the number of Abraham's future descendants in Genesis 15:5?",
                    options = listOf(
                        "The cedars of the mountains",
                        "The rivers of the earth",
                        "The stars in the sky",
                        "The flocks of Canaan"
                    ),
                    correctIndex = 2,
                    explanation = "In Genesis 15:5, God brought Abraham outside and told him to look toward heaven and count the stars if he could."
                ),
                QuizQuestion(
                    question = "What did God provide as a substitute sacrifice on Mount Moriah instead of Isaac?",
                    options = listOf(
                        "A ram caught in a thicket by its horns",
                        "A spotless white dove",
                        "A young bull from the valley",
                        "Two turtledoves"
                    ),
                    correctIndex = 0,
                    explanation = "Genesis 22:13 says Abraham lifted his eyes and saw a ram caught in the thicket by its horns, and offered it in Isaac's place."
                )
            )
        ),

        // 28: Sarah
        HeroLearningPack(
            characterId = 28,
            memoryVerseRef = "Genesis 18:14",
            memoryVerseText = "Is anything too hard for Yahweh? At the set time I will return to you, when the season comes around, and Sarah will have a son.",
            connectedHeroIds = listOf(3, 4, 22),
            quiz = listOf(
                QuizQuestion(
                    question = "How did Sarah react when she overheard that she would bear a son in her old age?",
                    options = listOf(
                        "She immediately prepared a feast",
                        "She laughed to herself inside the tent",
                        "She wept in sorrow",
                        "She ran to tell the neighbors"
                    ),
                    correctIndex = 1,
                    explanation = "In Genesis 18:12, Sarah laughed within herself because both she and Abraham were advanced in years."
                ),
                QuizQuestion(
                    question = "How old was Sarah when her promised son Isaac was born?",
                    options = listOf(
                        "Seventy years old",
                        "Eighty years old",
                        "Ninety years old",
                        "One hundred years old"
                    ),
                    correctIndex = 2,
                    explanation = "Genesis 17:17 and 21:2-5 show that Sarah was ninety years old and Abraham was one hundred when Isaac was born."
                ),
                QuizQuestion(
                    question = "What does the name Isaac mean, echoing Sarah's words in Genesis 21:6?",
                    options = listOf(
                        "God remembers",
                        "Prince of peace",
                        "He laughs",
                        "Child of promise"
                    ),
                    correctIndex = 2,
                    explanation = "Isaac means 'he laughs,' and in Genesis 21:6 Sarah declared that God had made her laugh with joy."
                )
            )
        ),

        // 4: Isaac & Rebekah
        HeroLearningPack(
            characterId = 4,
            memoryVerseRef = "Genesis 26:24",
            memoryVerseText = "Don't be afraid, for I am with you, and will bless you, and multiply your seed for my servant Abraham's sake.",
            connectedHeroIds = listOf(3, 28, 5),
            quiz = listOf(
                QuizQuestion(
                    question = "How did Abraham's servant recognize Rebekah as the chosen wife for Isaac?",
                    options = listOf(
                        "She offered water both to him and to his camels",
                        "She carried a golden seal from Bethuel",
                        "She sang a hymn of Abraham at the gate",
                        "She met him on the road to Beersheba"
                    ),
                    correctIndex = 0,
                    explanation = "In Genesis 24:14-20, the servant prayed for this exact sign, and Rebekah quickly drew water for him and all his camels."
                ),
                QuizQuestion(
                    question = "What did the Lord tell Rebekah about the twins struggling inside her womb?",
                    options = listOf(
                        "Both would rule Egypt together",
                        "The older would serve the younger",
                        "They would never leave Beersheba",
                        "One would be a priest and the other a scribe"
                    ),
                    correctIndex = 1,
                    explanation = "Genesis 25:23 records God's word to Rebekah that two nations were in her womb and the older would serve the younger."
                ),
                QuizQuestion(
                    question = "How did Isaac respond when Philistine herdsmen quarreled over the wells he dug?",
                    options = listOf(
                        "He raised an army to defend the wells",
                        "He sealed the wells with boulders",
                        "He moved on and dug new wells until they found peace at Rehoboth",
                        "He returned to Mesopotamia"
                    ),
                    correctIndex = 2,
                    explanation = "In Genesis 26:19-22, Isaac avoided strife by moving on until he dug a well without contention, naming it Rehoboth."
                )
            )
        ),

        // 5: Jacob
        HeroLearningPack(
            characterId = 5,
            memoryVerseRef = "Genesis 28:15",
            memoryVerseText = "Behold, I am with you, and will keep you, wherever you go, and will bring you again into this land. For I will not leave you until I have done that which I have spoken of to you.",
            connectedHeroIds = listOf(4, 6, 3),
            quiz = listOf(
                QuizQuestion(
                    question = "What did Jacob see in his dream at Bethel while fleeing from Esau?",
                    options = listOf(
                        "A burning bush on a hillside",
                        "A stairway reaching to heaven with angels ascending and descending",
                        "Seven fat cows coming out of a river",
                        "A chariot of fire crossing the Jordan"
                    ),
                    correctIndex = 1,
                    explanation = "Genesis 28:12 describes Jacob's dream of a ladder or stairway set on earth reaching to heaven with God's angels on it."
                ),
                QuizQuestion(
                    question = "What new name did God give Jacob after he wrestled at Peniel?",
                    options = listOf(
                        "Judah",
                        "Ephraim",
                        "Israel",
                        "Abraham"
                    ),
                    correctIndex = 2,
                    explanation = "In Genesis 32:28, Jacob's name was changed to Israel because he had struggled with God and with men and prevailed."
                ),
                QuizQuestion(
                    question = "How did Esau greet Jacob when the two brothers finally reunited?",
                    options = listOf(
                        "He ran to meet him, embraced him, and wept",
                        "He demanded double his lost birthright",
                        "He refused to cross the river",
                        "He sent him back to Laban"
                    ),
                    correctIndex = 0,
                    explanation = "Genesis 33:4 says Esau ran to meet Jacob, embraced him, fell on his neck, kissed him, and they wept."
                )
            )
        ),

        // 6: Joseph
        HeroLearningPack(
            characterId = 6,
            memoryVerseRef = "Genesis 50:20",
            memoryVerseText = "As for you, you meant evil against me, but God meant it for good, to save many people alive, as is happening today.",
            connectedHeroIds = listOf(5, 7, 20),
            quiz = listOf(
                QuizQuestion(
                    question = "Whose dreams did Joseph interpret while imprisoned in Egypt before appearing before Pharaoh?",
                    options = listOf(
                        "Potiphar and his captain of the guard",
                        "Pharaoh's chief cupbearer and chief baker",
                        "Two Midianite spice merchants",
                        "The high priest of On and his scribe"
                    ),
                    correctIndex = 1,
                    explanation = "Genesis 40:1-22 recounts how Joseph accurately interpreted the dreams of Pharaoh's cupbearer and baker in prison."
                ),
                QuizQuestion(
                    question = "What did Pharaoh's dreams of seven cows and seven ears of grain foretell?",
                    options = listOf(
                        "Seven years of war followed by seven years of peace",
                        "Seven years of abundance followed by seven years of severe famine",
                        "Seven plagues upon the Nile River",
                        "Seven kings who would rule Egypt"
                    ),
                    correctIndex = 1,
                    explanation = "In Genesis 41:25-30, Joseph explained that God was showing Pharaoh seven years of plenty followed by seven years of famine."
                ),
                QuizQuestion(
                    question = "What item did Joseph have hidden in Benjamin's grain sack to test his brothers?",
                    options = listOf(
                        "Pharaoh's signet ring",
                        "A golden chain",
                        "Joseph's silver cup",
                        "A carved ivory staff"
                    ),
                    correctIndex = 2,
                    explanation = "Genesis 44:2 says Joseph instructed his steward to put his silver cup in the mouth of the youngest brother's sack."
                )
            )
        ),

        // 7: Moses
        HeroLearningPack(
            characterId = 7,
            memoryVerseRef = "Exodus 14:13-14",
            memoryVerseText = "Don't be afraid. Stand still, and see the salvation of Yahweh, which he will work for you today. Yahweh will fight for you, and you shall be still.",
            connectedHeroIds = listOf(8, 15, 23, 37),
            quiz = listOf(
                QuizQuestion(
                    question = "How did God reveal Himself to Moses near Mount Horeb?",
                    options = listOf(
                        "In a bush that burned with fire without being consumed",
                        "Through a scroll dropped from the sky",
                        "In a silent whisper inside Pharaoh's palace",
                        "Through a vision of twelve stars"
                    ),
                    correctIndex = 0,
                    explanation = "Exodus 3:2-4 tells how the angel of the Lord appeared to Moses in a flame of fire out of a bush that did not burn up."
                ),
                QuizQuestion(
                    question = "What was the tenth and final plague that led Pharaoh to let Israel go?",
                    options = listOf(
                        "Three days of darkness across Egypt",
                        "A swarm of locusts covering the land",
                        "The death of every firstborn in Egypt",
                        "The Nile turning to blood"
                    ),
                    correctIndex = 2,
                    explanation = "Exodus 12:29-31 records the death of the firstborn, after which Pharaoh summoned Moses and Aaron and told Israel to leave."
                ),
                QuizQuestion(
                    question = "On which mountain did Moses receive the Ten Commandments from God?",
                    options = listOf(
                        "Mount Carmel",
                        "Mount Sinai",
                        "Mount Hermon",
                        "Mount Tabor"
                    ),
                    correctIndex = 1,
                    explanation = "Exodus 19-20 and 31:18 describe God giving the two tablets of the testimony to Moses on Mount Sinai."
                )
            )
        ),

        // 8: Joshua
        HeroLearningPack(
            characterId = 8,
            memoryVerseRef = "Joshua 1:9",
            memoryVerseText = "Haven't I commanded you? Be strong and courageous. Don't be afraid. Don't be dismayed, for Yahweh your God is with you wherever you go.",
            connectedHeroIds = listOf(7, 29, 9),
            quiz = listOf(
                QuizQuestion(
                    question = "What happened when the priests carrying the ark stepped into the Jordan River?",
                    options = listOf(
                        "A stone bridge rose from the riverbed",
                        "The upstream waters stopped flowing so Israel crossed on dry ground",
                        "The river froze solid for three days",
                        "Boats arrived from Jericho"
                    ),
                    correctIndex = 1,
                    explanation = "Joshua 3:15-17 reports that the waters coming from upstream stood in a heap, allowing all Israel to cross on dry ground."
                ),
                QuizQuestion(
                    question = "How many times did Israel march around Jericho on the seventh day?",
                    options = listOf(
                        "Once",
                        "Three times",
                        "Seven times",
                        "Twelve times"
                    ),
                    correctIndex = 2,
                    explanation = "In Joshua 6:15-20, Israel marched around Jericho seven times on the seventh day, blew the trumpets, shouted, and the wall fell."
                ),
                QuizQuestion(
                    question = "What declaration did Joshua make to Israel during his farewell address at Shechem?",
                    options = listOf(
                        "As for me and my house, we will serve Yahweh",
                        "Build a new temple before the harvest",
                        "Never speak with the neighboring nations",
                        "Choose a king from the tribe of Judah"
                    ),
                    correctIndex = 0,
                    explanation = "In Joshua 24:15, Joshua challenged Israel to choose whom they would serve and declared that he and his house would serve the Lord."
                )
            )
        ),

        // 29: Rahab
        HeroLearningPack(
            characterId = 29,
            memoryVerseRef = "Joshua 2:11",
            memoryVerseText = "For Yahweh your God, he is God in heaven above, and on earth beneath.",
            connectedHeroIds = listOf(8, 11, 13, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "Where did Rahab hide the two Israelite spies on her roof in Jericho?",
                    options = listOf(
                        "Under stalks of flax",
                        "Inside empty clay jars",
                        "Behind bundles of wool",
                        "Beneath a pile of timber"
                    ),
                    correctIndex = 0,
                    explanation = "Joshua 2:6 states that Rahab brought the spies up to the roof and hid them under the stalks of flax laid out there."
                ),
                QuizQuestion(
                    question = "What sign did Rahab tie in her window so her household would be spared?",
                    options = listOf(
                        "A white linen banner",
                        "A scarlet cord",
                        "A branch of olive leaves",
                        "A bronze lamp"
                    ),
                    correctIndex = 1,
                    explanation = "In Joshua 2:18-21, the spies instructed Rahab to bind a scarlet cord in the window through which she lowered them."
                ),
                QuizQuestion(
                    question = "In which New Testament genealogy is Rahab honored as an ancestor of Jesus?",
                    options = listOf(
                        "The Gospel of Mark",
                        "The Gospel of Matthew",
                        "The Book of Acts",
                        "The Letter to the Galatians"
                    ),
                    correctIndex = 1,
                    explanation = "Matthew 1:5 lists Rahab as the mother of Boaz in the Messianic genealogy of Jesus Christ."
                )
            )
        ),

        // 9: Deborah
        HeroLearningPack(
            characterId = 9,
            memoryVerseRef = "Judges 5:31",
            memoryVerseText = "So let all your enemies perish, Yahweh, but let those who love him be as the sun when it rises in its strength.",
            connectedHeroIds = listOf(8, 10, 30),
            quiz = listOf(
                QuizQuestion(
                    question = "Where did Deborah sit to judge Israel and settle disputes?",
                    options = listOf(
                        "At the gate of Jericho",
                        "Under the palm tree of Deborah in the hill country of Ephraim",
                        "Inside the tabernacle at Shiloh",
                        "Beside the Sea of Galilee"
                    ),
                    correctIndex = 1,
                    explanation = "Judges 4:5 says Deborah held court under the palm tree of Deborah between Ramah and Bethel in Ephraim."
                ),
                QuizQuestion(
                    question = "Which military commander asked Deborah to accompany him into battle against Sisera?",
                    options = listOf(
                        "Gideon",
                        "Jephthah",
                        "Barak",
                        "Othniel"
                    ),
                    correctIndex = 2,
                    explanation = "In Judges 4:6-8, Deborah summoned Barak son of Abinoam, and he insisted he would only go if she went with him."
                ),
                QuizQuestion(
                    question = "Who ultimately defeated the fleeing Canaanite commander Sisera, fulfilling Deborah's prophecy?",
                    options = listOf(
                        "Jael, the wife of Heber the Kenite",
                        "Barak's youngest brother",
                        "A watchman from Naphtali",
                        "Deborah's husband Lappidoth"
                    ),
                    correctIndex = 0,
                    explanation = "Judges 4:9 and 4:17-22 tell how the Lord delivered Sisera into the hand of a woman, Jael, in her tent."
                )
            )
        ),

        // 10: Gideon
        HeroLearningPack(
            characterId = 10,
            memoryVerseRef = "Judges 6:12",
            memoryVerseText = "Yahweh's angel appeared to him, and said to him, 'Yahweh is with you, you mighty man of valor!'",
            connectedHeroIds = listOf(9, 30, 12),
            quiz = listOf(
                QuizQuestion(
                    question = "What was Gideon doing when the angel of the Lord first appeared to him?",
                    options = listOf(
                        "Guarding the city wall at night",
                        "Threshing wheat in a winepress to hide it from the Midianites",
                        "Herding sheep near Mount Sinai",
                        "Offering sacrifices at Shiloh"
                    ),
                    correctIndex = 1,
                    explanation = "Judges 6:11 shows Gideon beating out wheat in a winepress to keep it hidden from Midianite raiders."
                ),
                QuizQuestion(
                    question = "To how many men did God reduce Gideon's army before attacking the Midianites?",
                    options = listOf(
                        "300 men",
                        "1,000 men",
                        "3,000 men",
                        "10,000 men"
                    ),
                    correctIndex = 0,
                    explanation = "In Judges 7:7, the Lord told Gideon He would deliver Israel with the 300 men who lapped water from their hands."
                ),
                QuizQuestion(
                    question = "What did Gideon's 300 men carry into the night attack on the Midianite camp?",
                    options = listOf(
                        "Iron chariots and spears",
                        "Bows, arrows, and shields",
                        "Trumpets, empty jars, and torches",
                        "Slings and five smooth stones"
                    ),
                    correctIndex = 2,
                    explanation = "Judges 7:16 describes Gideon giving each man a trumpet and an empty pitcher with a torch inside."
                )
            )
        ),

        // 30: Samson
        HeroLearningPack(
            characterId = 30,
            memoryVerseRef = "Judges 16:28",
            memoryVerseText = "Lord Yahweh, remember me, please, and strengthen me, please, only this once, God.",
            connectedHeroIds = listOf(9, 10, 12, 13),
            quiz = listOf(
                QuizQuestion(
                    question = "What lifelong vow was placed on Samson even before his birth?",
                    options = listOf(
                        "The vow of a Nazirite",
                        "The vow of a Levite scribe",
                        "The vow of a silent watchman",
                        "The vow of a temple builder"
                    ),
                    correctIndex = 0,
                    explanation = "Judges 13:5 records the angel's message that no razor would touch Samson's head because he would be a Nazirite to God from the womb."
                ),
                QuizQuestion(
                    question = "Who persistently pressed Samson until he revealed the secret of his strength?",
                    options = listOf(
                        "Jael",
                        "Delilah",
                        "Michal",
                        "Athaliah"
                    ),
                    correctIndex = 1,
                    explanation = "In Judges 16:15-19, Delilah pressed Samson daily until he told her his hair had never been cut, and she had his locks shaved."
                ),
                QuizQuestion(
                    question = "How did Samson bring down the Philistine temple of Dagon in his final act?",
                    options = listOf(
                        "He set fire to the wooden roof beams",
                        "He collapsed the city aqueduct",
                        "He pushed apart the two central pillars supporting the temple",
                        "He led an army through the main gate"
                    ),
                    correctIndex = 2,
                    explanation = "Judges 16:29-30 tells how Samson braced himself against the two middle pillars, prayed for strength, and brought the temple down."
                )
            )
        ),

        // 11: Ruth
        HeroLearningPack(
            characterId = 11,
            memoryVerseRef = "Ruth 1:16",
            memoryVerseText = "Wherever you go, I will go; and wherever you stay, I will stay. Your people will be my people, and your God my God.",
            connectedHeroIds = listOf(29, 13, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "To whom did Ruth speak her famous pledge of loyalty?",
                    options = listOf(
                        "Her sister Orpah",
                        "Her mother-in-law Naomi",
                        "The elders of Bethlehem",
                        "The mother of Boaz"
                    ),
                    correctIndex = 1,
                    explanation = "In Ruth 1:16-17, Ruth refused to leave her widowed mother-in-law Naomi and traveled with her from Moab to Bethlehem."
                ),
                QuizQuestion(
                    question = "How did Ruth provide food for herself and Naomi after arriving in Bethlehem?",
                    options = listOf(
                        "By baking bread for the palace",
                        "By weaving linen at the city gate",
                        "By gleaning leftover grain in the fields of Boaz",
                        "By trading spices from Moab"
                    ),
                    correctIndex = 2,
                    explanation = "Ruth 2:2-8 describes Ruth going out to glean ears of barley behind the reapers in the field belonging to Boaz."
                ),
                QuizQuestion(
                    question = "Which famous king of Israel was the great-grandson of Ruth and Boaz?",
                    options = listOf(
                        "King Saul",
                        "King David",
                        "King Hezekiah",
                        "King Josiah"
                    ),
                    correctIndex = 1,
                    explanation = "Ruth 4:17-22 traces the lineage from Boaz and Ruth to Obed, then Jesse, and then King David."
                )
            )
        ),

        // 31: Hannah
        HeroLearningPack(
            characterId = 31,
            memoryVerseRef = "1 Samuel 1:27",
            memoryVerseText = "For this child I prayed; and Yahweh has given me my petition which I asked of him.",
            connectedHeroIds = listOf(12, 28, 22),
            quiz = listOf(
                QuizQuestion(
                    question = "What did Eli the priest mistakenly think when he saw Hannah praying silently at Shiloh?",
                    options = listOf(
                        "That she was a spy from Philistia",
                        "That she was drunk",
                        "That she had lost her voice",
                        "That she was reciting a psalm aloud"
                    ),
                    correctIndex = 1,
                    explanation = "In 1 Samuel 1:12-14, Hannah's lips moved without sound as she prayed from her heart, so Eli thought she was intoxicated."
                ),
                QuizQuestion(
                    question = "What vow did Hannah make to the Lord if He gave her a son?",
                    options = listOf(
                        "She would give him back to serve the Lord all the days of his life",
                        "She would build a new altar in Ramah",
                        "She would fast every Sabbath for seven years",
                        "She would name him after Eli"
                    ),
                    correctIndex = 0,
                    explanation = "1 Samuel 1:11 records Hannah's vow to dedicate her son to the Lord for his entire life, with no razor touching his head."
                ),
                QuizQuestion(
                    question = "What gift did Hannah bring to young Samuel each year when she visited Shiloh?",
                    options = listOf(
                        "A silver trumpet",
                        "A scroll of the law",
                        "A little robe she had made for him",
                        "A jar of olive oil"
                    ),
                    correctIndex = 2,
                    explanation = "1 Samuel 2:19 notes that Hannah made Samuel a little robe and brought it to him year by year at the annual sacrifice."
                )
            )
        ),

        // 12: Samuel
        HeroLearningPack(
            characterId = 12,
            memoryVerseRef = "1 Samuel 15:22",
            memoryVerseText = "Behold, to obey is better than sacrifice, and to listen than the fat of rams.",
            connectedHeroIds = listOf(31, 13, 10),
            quiz = listOf(
                QuizQuestion(
                    question = "How did Eli tell young Samuel to answer when God called him in the night?",
                    options = listOf(
                        "Speak, Yahweh; for your servant hears",
                        "Who enters the house of the Lord?",
                        "Send me to the elders of Israel",
                        "Show me a sign before dawn"
                    ),
                    correctIndex = 0,
                    explanation = "In 1 Samuel 3:9-10, Eli realized the Lord was calling the boy and told him to reply, 'Speak, Yahweh; for your servant hears.'"
                ),
                QuizQuestion(
                    question = "What stone monument did Samuel set up after God helped Israel defeat the Philistines?",
                    options = listOf(
                        "Bethel",
                        "Gilgal",
                        "Ebenezer",
                        "Mizpah"
                    ),
                    correctIndex = 2,
                    explanation = "1 Samuel 7:12 says Samuel set up a stone and called it Ebenezer, saying, 'Yahweh helped us until now.'"
                ),
                QuizQuestion(
                    question = "What truth did God remind Samuel of when choosing David over Jesse's older sons?",
                    options = listOf(
                        "The tallest warrior always leads the army",
                        "Man looks at the outward appearance, but Yahweh looks at the heart",
                        "Only a firstborn son may be anointed king",
                        "Wisdom belongs only to the elders"
                    ),
                    correctIndex = 1,
                    explanation = "In 1 Samuel 16:7, God told Samuel not to look at appearance or height, because the Lord looks at the heart."
                )
            )
        ),

        // 13: David
        HeroLearningPack(
            characterId = 13,
            memoryVerseRef = "Psalm 23:1",
            memoryVerseText = "Yahweh is my shepherd; I shall lack nothing.",
            connectedHeroIds = listOf(12, 14, 11, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "What did young David pick up from the stream before facing Goliath?",
                    options = listOf(
                        "A bronze dagger",
                        "Five smooth stones",
                        "An iron spearhead",
                        "Three wooden arrows"
                    ),
                    correctIndex = 1,
                    explanation = "1 Samuel 17:40 states that David chose five smooth stones from the brook and took his sling to face Goliath."
                ),
                QuizQuestion(
                    question = "Which son of King Saul became David's fiercely loyal covenant friend?",
                    options = listOf(
                        "Ishbosheth",
                        "Abner",
                        "Jonathan",
                        "Absalom"
                    ),
                    correctIndex = 2,
                    explanation = "1 Samuel 18:1-4 describes the deep covenant friendship between Jonathan and David."
                ),
                QuizQuestion(
                    question = "Which prophet confronted David with a parable about a poor man's lamb after his sin with Bathsheba?",
                    options = listOf(
                        "Samuel",
                        "Nathan",
                        "Elijah",
                        "Gad"
                    ),
                    correctIndex = 1,
                    explanation = "In 2 Samuel 12:1-13, the prophet Nathan told David the parable of the ewe lamb, leading David to confess his sin."
                )
            )
        ),

        // 14: Solomon
        HeroLearningPack(
            characterId = 14,
            memoryVerseRef = "Proverbs 3:5-6",
            memoryVerseText = "Trust in Yahweh with all your heart, and don't lean on your own understanding. In all your ways acknowledge him, and he will make your paths straight.",
            connectedHeroIds = listOf(13, 18, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "What did Solomon ask God for when the Lord appeared to him in a dream at Gibeon?",
                    options = listOf(
                        "Long life and victory over all enemies",
                        "A discerning heart to govern God's people wisely",
                        "Treasures of gold and silver from Ophir",
                        "A fleet of ships on the Mediterranean"
                    ),
                    correctIndex = 1,
                    explanation = "In 1 Kings 3:9, Solomon asked for an understanding heart to judge Israel and discern between good and evil."
                ),
                QuizQuestion(
                    question = "What monumental structure did Solomon build in Jerusalem that his father David had planned?",
                    options = listOf(
                        "The Temple of the Lord",
                        "The Wall of Nehemiah",
                        "The Tower of Siloam",
                        "The Aqueduct of Hezekiah"
                    ),
                    correctIndex = 0,
                    explanation = "1 Kings 6 and 8 record Solomon building and dedicating the first Temple of the Lord in Jerusalem."
                ),
                QuizQuestion(
                    question = "Which foreign ruler traveled to Jerusalem to test Solomon's renowned wisdom with hard questions?",
                    options = listOf(
                        "The King of Assyria",
                        "The Queen of Sheba",
                        "The Pharaoh of Egypt",
                        "The King of Babylon"
                    ),
                    correctIndex = 1,
                    explanation = "1 Kings 10:1-7 recounts the visit of the Queen of Sheba, who marveled that not even half of Solomon's wisdom had been told to her."
                )
            )
        ),

        // 15: Elijah
        HeroLearningPack(
            characterId = 15,
            memoryVerseRef = "1 Kings 18:21",
            memoryVerseText = "How long will you waver between the two sides? If Yahweh is God, follow him; but if Baal, then follow him.",
            connectedHeroIds = listOf(16, 7, 34, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "How did God feed Elijah while he hid by the brook Kerith during the drought?",
                    options = listOf(
                        "Manna fell on the rocks each morning",
                        "Ravens brought him bread and meat morning and evening",
                        "Shepherds left milk and figs by the stream",
                        "Fish swam into a shallow pool"
                    ),
                    correctIndex = 1,
                    explanation = "1 Kings 17:4-6 tells how God commanded ravens to bring Elijah bread and meat every morning and evening."
                ),
                QuizQuestion(
                    question = "What happened on Mount Carmel after Elijah poured water over his altar and prayed?",
                    options = listOf(
                        "Rain flooded the valley immediately",
                        "Fire from the Lord fell and consumed the offering, wood, stones, and water",
                        "The prophets of Baal surrendered before he prayed",
                        "An earthquake split the mountain in two"
                    ),
                    correctIndex = 1,
                    explanation = "In 1 Kings 18:38, fire from Yahweh fell and consumed the burnt offering, the wood, the stones, the dust, and the water in the trench."
                ),
                QuizQuestion(
                    question = "How did God speak to Elijah on Mount Horeb after the wind, earthquake, and fire?",
                    options = listOf(
                        "Through a booming thunderclap",
                        "Through a still small voice",
                        "Through writing on a cliff wall",
                        "Through a messenger from Samaria"
                    ),
                    correctIndex = 1,
                    explanation = "1 Kings 19:11-12 explains that the Lord was not in the wind, earthquake, or fire, but spoke in a gentle whisper or still small voice."
                )
            )
        ),

        // 16: Elisha
        HeroLearningPack(
            characterId = 16,
            memoryVerseRef = "2 Kings 6:16",
            memoryVerseText = "Don't be afraid, for those who are with us are more than those who are with them.",
            connectedHeroIds = listOf(15, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "What did Elisha ask Elijah for just before Elijah was taken up to heaven?",
                    options = listOf(
                        "Elijah's staff of office",
                        "A double portion of Elijah's spirit",
                        "A prophetic scroll of Israel's kings",
                        "Protection from King Ahab"
                    ),
                    correctIndex = 1,
                    explanation = "In 2 Kings 2:9, Elisha asked to inherit a double portion of Elijah's spirit as his prophetic successor."
                ),
                QuizQuestion(
                    question = "What did Elisha instruct the Syrian commander Naaman to do to be healed of leprosy?",
                    options = listOf(
                        "Offer seven bulls at Bethel",
                        "Fast for forty days in Samaria",
                        "Wash seven times in the Jordan River",
                        "Drink from the spring of Jericho"
                    ),
                    correctIndex = 2,
                    explanation = "2 Kings 5:10-14 tells how Elisha sent word for Naaman to dip seven times in the Jordan, and his flesh was restored."
                ),
                QuizQuestion(
                    question = "What did Elisha's servant see at Dothan when the Lord opened his eyes?",
                    options = listOf(
                        "An Israelite army marching from Jerusalem",
                        "The hills full of horses and chariots of fire all around Elisha",
                        "A sudden storm scattering the Arameans",
                        "Elijah returning from heaven"
                    ),
                    correctIndex = 1,
                    explanation = "In 2 Kings 6:17, the Lord opened the servant's eyes and he saw the mountain full of horses and chariots of fire surrounding Elisha."
                )
            )
        ),

        // 17: Esther
        HeroLearningPack(
            characterId = 17,
            memoryVerseRef = "Esther 4:14",
            memoryVerseText = "Who knows if you haven't come to the kingdom for such a time as this?",
            connectedHeroIds = listOf(20, 33, 11),
            quiz = listOf(
                QuizQuestion(
                    question = "Who raised Esther as his own daughter and urged her to intercede for the Jewish people?",
                    options = listOf(
                        "Nehemiah",
                        "Mordecai",
                        "Ezra",
                        "Zerubbabel"
                    ),
                    correctIndex = 1,
                    explanation = "Esther 2:7 and 4:13-14 describe Mordecai, Esther's older cousin who adopted her and challenged her to speak to the king."
                ),
                QuizQuestion(
                    question = "What did Esther ask the Jews of Susa to do for three days before she approached King Xerxes?",
                    options = listOf(
                        "Gather weapons at the palace gate",
                        "Leave the city under cover of night",
                        "Fast with her, neither eating nor drinking",
                        "Send a petition to the governors"
                    ),
                    correctIndex = 2,
                    explanation = "In Esther 4:16, Esther asked all the Jews in Susa to fast for three days and nights as she prepared to go to the king."
                ),
                QuizQuestion(
                    question = "Which annual Jewish festival celebrates the deliverance recorded in the Book of Esther?",
                    options = listOf(
                        "Passover",
                        "Purim",
                        "Pentecost",
                        "Tabernacles"
                    ),
                    correctIndex = 1,
                    explanation = "Esther 9:26-28 explains that the days of celebration were named Purim after the 'pur' or lot Haman cast to destroy the Jews."
                )
            )
        ),

        // 18: Job
        HeroLearningPack(
            characterId = 18,
            memoryVerseRef = "Job 19:25",
            memoryVerseText = "But as for me, I know that my Redeemer lives. In the end, he will stand upon the earth.",
            connectedHeroIds = listOf(14, 13, 20),
            quiz = listOf(
                QuizQuestion(
                    question = "How did Job respond immediately after losing his livestock, servants, and children?",
                    options = listOf(
                        "He cursed God and left Uz",
                        "He fell to the ground in worship and blessed the name of the Lord",
                        "He blamed his three friends for his losses",
                        "He refused to speak to anyone for a year"
                    ),
                    correctIndex = 1,
                    explanation = "Job 1:20-22 says Job tore his robe, fell to the ground, worshiped, and said, 'Yahweh gave, and Yahweh has taken away. Blessed be Yahweh's name.'"
                ),
                QuizQuestion(
                    question = "From what did the Lord finally answer Job near the end of the book?",
                    options = listOf(
                        "A pillar of cloud",
                        "A whirlwind",
                        "A dream at midnight",
                        "A prophet from Edom"
                    ),
                    correctIndex = 1,
                    explanation = "Job 38:1 states that Yahweh answered Job out of the whirlwind, revealing His sovereign wisdom in creation."
                ),
                QuizQuestion(
                    question = "When did the Lord restore Job's fortunes and give him twice as much as before?",
                    options = listOf(
                        "After Job prayed for his friends",
                        "After Job rebuilt his house",
                        "After Job traveled to Jerusalem",
                        "After Job offered a silver talent"
                    ),
                    correctIndex = 0,
                    explanation = "Job 42:10 records that the Lord restored Job's fortunes when he prayed for his friends, giving him twice as much as he had before."
                )
            )
        ),

        // 19: Isaiah
        HeroLearningPack(
            characterId = 19,
            memoryVerseRef = "Isaiah 6:8",
            memoryVerseText = "I heard the Lord's voice, saying, 'Whom shall I send, and who will go for us?' Then I said, 'Here I am. Send me!'",
            connectedHeroIds = listOf(32, 34, 23, 22),
            quiz = listOf(
                QuizQuestion(
                    question = "What vision did Isaiah see in the year that King Uzziah died?",
                    options = listOf(
                        "A valley of dry bones coming to life",
                        "The Lord seated on a high and lofty throne surrounded by seraphim",
                        "Four beasts rising out of the sea",
                        "A plumb line held beside a wall"
                    ),
                    correctIndex = 1,
                    explanation = "Isaiah 6:1-3 describes the Lord seated on a high throne with seraphim calling out, 'Holy, holy, holy is Yahweh of Armies!'"
                ),
                QuizQuestion(
                    question = "What did a seraph touch to Isaiah's lips to cleanse his guilt?",
                    options = listOf(
                        "Hyssop dipped in water",
                        "A live coal taken from the altar with tongs",
                        "A drop of anointing oil",
                        "A scroll of prophecy"
                    ),
                    correctIndex = 1,
                    explanation = "In Isaiah 6:6-7, a seraph flew with a burning coal from the altar, touched Isaiah's mouth, and declared his sin atoned for."
                ),
                QuizQuestion(
                    question = "Which famous chapter of Isaiah foretells the Suffering Servant pierced for our transgressions?",
                    options = listOf(
                        "Isaiah 1",
                        "Isaiah 24",
                        "Isaiah 53",
                        "Isaiah 66"
                    ),
                    correctIndex = 2,
                    explanation = "Isaiah 53:5 proclaims that He was pierced for our transgressions and crushed for our iniquities, fulfilled in Jesus Christ."
                )
            )
        ),

        // 32: Jeremiah
        HeroLearningPack(
            characterId = 32,
            memoryVerseRef = "Jeremiah 29:11",
            memoryVerseText = "For I know the thoughts that I think toward you, says Yahweh, thoughts of peace, and not of evil, to give you hope and a future.",
            connectedHeroIds = listOf(19, 20, 33, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "Why did Jeremiah hesitate when God first called him to be a prophet?",
                    options = listOf(
                        "He lived too far from Jerusalem",
                        "He said he did not know how to speak because he was only a youth",
                        "He was serving in the king's army",
                        "He feared traveling by sea"
                    ),
                    correctIndex = 1,
                    explanation = "In Jeremiah 1:6-7, Jeremiah protested that he was only a child or youth, and God reassured him not to be afraid."
                ),
                QuizQuestion(
                    question = "What object lesson did God show Jeremiah at the potter's house?",
                    options = listOf(
                        "A broken lamp that could not be mended",
                        "Clay reshaped by the potter into another vessel as seemed best to him",
                        "Two baskets of early and late figs",
                        "A linen belt buried by the Euphrates"
                    ),
                    correctIndex = 1,
                    explanation = "Jeremiah 18:1-6 shows the potter reworking marred clay on the wheel, illustrating God's sovereign authority over Israel."
                ),
                QuizQuestion(
                    question = "What did God promise in Jeremiah 31:31-33 regarding the New Covenant?",
                    options = listOf(
                        "He would carve it on larger tablets of gold",
                        "He would write His law on His people's hearts",
                        "He would send it only to the priests",
                        "He would seal it until the end of time"
                    ),
                    correctIndex = 1,
                    explanation = "Jeremiah 31:33 promises a new covenant in which God will put His law within His people and write it on their hearts."
                )
            )
        ),

        // 20: Daniel
        HeroLearningPack(
            characterId = 20,
            memoryVerseRef = "Daniel 6:26-27",
            memoryVerseText = "For he is the living God, and steadfast forever. His kingdom is that which will not be destroyed. He delivers and rescues, and he works signs and wonders in heaven and in earth.",
            connectedHeroIds = listOf(6, 32, 17, 26),
            quiz = listOf(
                QuizQuestion(
                    question = "What did Daniel and his three friends ask to eat instead of the Babylonian king's royal food?",
                    options = listOf(
                        "Unleavened bread and milk",
                        "Vegetables and water",
                        "Fish and figs",
                        "Barley cakes and honey"
                    ),
                    correctIndex = 1,
                    explanation = "Daniel 1:12-15 records that Daniel requested a ten-day test of vegetables and water, after which they looked healthier than the others."
                ),
                QuizQuestion(
                    question = "Why was Daniel thrown into the den of lions under King Darius?",
                    options = listOf(
                        "He refused to interpret a royal dream",
                        "He continued praying to God three times a day despite the king's decree",
                        "He led a rebellion in Babylon",
                        "He refused to bow to a golden statue on the plain of Dura"
                    ),
                    correctIndex = 1,
                    explanation = "In Daniel 6:10-16, Daniel kept praying toward Jerusalem three times a day even after a decree forbade praying to anyone but the king."
                ),
                QuizQuestion(
                    question = "How did God protect Daniel overnight inside the lions' den?",
                    options = listOf(
                        "He sent His angel to shut the lions' mouths",
                        "He put the lions into a deep sleep for seven days",
                        "He surrounded Daniel with a wall of fire",
                        "He opened a hidden tunnel out of the pit"
                    ),
                    correctIndex = 0,
                    explanation = "Daniel 6:22 records Daniel's testimony to the king: 'My God has sent his angel, and has shut the lions' mouths, and they have not hurt me.'"
                )
            )
        ),

        // 21: Jonah
        HeroLearningPack(
            characterId = 21,
            memoryVerseRef = "Jonah 2:9",
            memoryVerseText = "But I will sacrifice to you with the voice of thanksgiving. I will pay that which I have vowed. Salvation belongs to Yahweh.",
            connectedHeroIds = listOf(15, 23, 25),
            quiz = listOf(
                QuizQuestion(
                    question = "To which great Assyrian city did God command Jonah to preach?",
                    options = listOf(
                        "Babylon",
                        "Nineveh",
                        "Damascus",
                        "Tyre"
                    ),
                    correctIndex = 1,
                    explanation = "Jonah 1:2 records God's call for Jonah to go to Nineveh and cry out against its wickedness."
                ),
                QuizQuestion(
                    question = "Where did Jonah try to flee by ship instead of obeying God?",
                    options = listOf(
                        "Tarshish",
                        "Cyprus",
                        "Alexandria",
                        "Crete"
                    ),
                    correctIndex = 0,
                    explanation = "In Jonah 1:3, Jonah went down to Joppa and boarded a ship bound for Tarshish to flee from the presence of the Lord."
                ),
                QuizQuestion(
                    question = "How did the people and king of Nineveh respond to Jonah's warning?",
                    options = listOf(
                        "They threw Jonah into prison",
                        "They ignored him and mocked his message",
                        "They believed God, proclaimed a fast, and turned from their evil ways",
                        "They fled the city for forty days"
                    ),
                    correctIndex = 2,
                    explanation = "Jonah 3:5-10 describes the people and king of Nineveh repenting in sackcloth and fasting, and God relented from bringing disaster."
                )
            )
        ),

        // 33: Nehemiah
        HeroLearningPack(
            characterId = 33,
            memoryVerseRef = "Nehemiah 8:10",
            memoryVerseText = "Don't be grieved, for the joy of Yahweh is your strength.",
            connectedHeroIds = listOf(17, 32, 20),
            quiz = listOf(
                QuizQuestion(
                    question = "What trusted position did Nehemiah hold in the palace of Persian King Artaxerxes?",
                    options = listOf(
                        "Chief architect",
                        "Cupbearer to the king",
                        "Captain of the royal guard",
                        "Royal treasurer"
                    ),
                    correctIndex = 1,
                    explanation = "Nehemiah 1:11 notes that Nehemiah was cupbearer to the king in the citadel of Susa."
                ),
                QuizQuestion(
                    question = "How long did it take Nehemiah and the people to finish rebuilding Jerusalem's wall?",
                    options = listOf(
                        "Fifty-two days",
                        "Seven months",
                        "Two years",
                        "Seven years"
                    ),
                    correctIndex = 0,
                    explanation = "Nehemiah 6:15 reports that the wall was completed in fifty-two days despite constant opposition."
                ),
                QuizQuestion(
                    question = "How did the builders protect themselves when enemies threatened to attack the wall project?",
                    options = listOf(
                        "They stopped building until Persian soldiers arrived",
                        "They worked only at midnight",
                        "They worked with one hand while holding a weapon in the other",
                        "They paid tribute to Sanballat"
                    ),
                    correctIndex = 2,
                    explanation = "Nehemiah 4:17-18 describes the builders carrying loads with one hand and holding a weapon with the other, with swords strapped at their sides."
                )
            )
        )
    )
}
