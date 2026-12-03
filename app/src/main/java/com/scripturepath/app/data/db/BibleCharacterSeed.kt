package com.scripturepath.app.data.db

object BibleCharacterSeed {
    val characters: List<CharacterEntity> = listOf(
        CharacterEntity(
            id = 1,
            name = "Adam & Eve",
            title = "The Very First Family",
            testament = "Old Testament",
            era = "Beginnings",
            bookAndChapter = "Genesis 3",
            additionalRefs = "Genesis 1; Genesis 2",
            summary = "God made a beautiful garden home for the first two people.",
            simpleStory = """
                In the very beginning, God made the whole world. He made the sun, the moon, the stars, the oceans, and every animal. Then God made the first man, Adam, and the first woman, Eve.

                God gave them a wonderful home called the Garden of Eden. Trees grew delicious fruit, rivers flowed with clear water, and Adam and Eve walked and talked with God like a close friend.

                God gave them only one rule: "You may eat from any tree in the garden, except one tree in the middle." One day, a sneaky snake tricked Eve into eating the fruit from that one tree. She shared it with Adam too.

                Right away, they felt afraid and hid. Even though they had to leave the garden because they broke the rule, God still loved them. He made clothes for them and promised that one day someone would come to fix what was broken.
            """.trimIndent(),
            lifeLesson = "Listening to God keeps us safe, and even when we make mistakes, God still loves us.",
            reflectionQuestion = "Why is it sometimes hard to follow a simple rule, and how can we ask God for help?",
            estimatedMinutes = 3,
            sortOrder = 1
        ),
        CharacterEntity(
            id = 27,
            name = "Cain & Abel",
            title = "Two Brothers and a Lesson About the Heart",
            testament = "Old Testament",
            era = "Beginnings",
            bookAndChapter = "Genesis 4",
            additionalRefs = "Hebrews 11; 1 John 3",
            summary = "Two brothers brought gifts to God, showing how much our attitude matters.",
            simpleStory = """
                Adam and Eve had two sons named Cain and Abel. Cain grew fruits and vegetables on a farm, and Abel took care of fluffy sheep.

                One day, both brothers brought a thank-you gift to God. Abel brought his very best lamb with a glad, loving heart. God was happy with Abel's gift.

                Cain did not give with a good heart, and when he saw God was pleased with Abel, Cain got super jealous and angry. God gently warned Cain, "Watch out! Anger is like a wild animal waiting at your door. You must rule over it."

                Sadly, Cain did not listen and hurt his brother Abel. Cain's story reminds us to stop jealousy early and bring our anger to God before it hurts someone we love.
            """.trimIndent(),
            lifeLesson = "God cares about our heart and wants us to choose love instead of jealousy.",
            reflectionQuestion = "What helps you calm down when you start feeling jealous or angry?",
            estimatedMinutes = 3,
            sortOrder = 2
        ),
        CharacterEntity(
            id = 2,
            name = "Noah",
            title = "The Man Who Built a Giant Boat",
            testament = "Old Testament",
            era = "Beginnings",
            bookAndChapter = "Genesis 7",
            additionalRefs = "Genesis 6; Genesis 8; Genesis 9",
            summary = "Noah trusted God and built a huge ark before a single drop of rain fell.",
            simpleStory = """
                Many years after Adam and Eve, people forgot about God and were unkind to one another. But one man named Noah loved God and tried to do what was right.

                God told Noah, "A big flood is coming. Build a giant wooden boat called an ark." Even though it had never rained like that before, Noah obeyed God. People laughed at him, but Noah kept hammering and building.

                When the boat was finished, God sent two of every kind of animal—lions, giraffes, birds, and tiny bugs—to walk right into the ark. Noah and his family went inside too, and God shut the door.

                It rained for forty days and forty nights until water covered the whole earth. Noah, his family, and all the animals were safe inside. When the water dried up, God put a bright rainbow in the sky as a promise never to flood the whole earth again.
            """.trimIndent(),
            lifeLesson = "Obeying God is always worth it, even when other people do not understand.",
            reflectionQuestion = "When have you had to do the right thing even though others laughed or disagreed?",
            estimatedMinutes = 4,
            sortOrder = 3
        ),
        CharacterEntity(
            id = 3,
            name = "Abraham",
            title = "The Father of a Big Family",
            testament = "Old Testament",
            era = "Patriarchs",
            bookAndChapter = "Genesis 12",
            additionalRefs = "Genesis 15; Genesis 17; Genesis 22",
            summary = "Abraham packed his bags and followed God to a brand-new home.",
            simpleStory = """
                Abraham lived in a big city with his wife, Sarah. One day, God spoke to Abraham: "Leave your home and go to a new land I will show you. I will make your family as many as the stars in the sky."

                Abraham did not even have a map! He did not know where he was going, but he trusted God. He packed his tents, his sheep, and his family, and started walking.

                Abraham and Sarah waited a very long time for a baby. When they were very old, God kept His promise and gave them a baby boy named Isaac. They laughed with joy!

                Because Abraham trusted God step by step, he became known as God's friend and the father of a huge family of faith.
            """.trimIndent(),
            lifeLesson = "Faith means taking the first step with God even when you cannot see the whole road.",
            reflectionQuestion = "What is one area in your life where you need to trust God step by step?",
            estimatedMinutes = 4,
            sortOrder = 4
        ),
        CharacterEntity(
            id = 28,
            name = "Sarah",
            title = "The Woman Who Laughed With Joy",
            testament = "Old Testament",
            era = "Patriarchs",
            bookAndChapter = "Genesis 21",
            additionalRefs = "Genesis 18; Hebrews 11",
            summary = "Sarah waited decades for a baby and learned that nothing is too hard for God.",
            simpleStory = """
                Sarah was Abraham's wife. For many, many years, Sarah dreamed of holding her own baby, but she grew old with white hair and still had no children.

                One sunny day, three special visitors stopped by their tent and told Abraham, "Next year, Sarah will have a baby boy!" Sarah was listening from inside the tent and laughed softly to herself—she thought she was way too old!

                God asked kindly, "Is anything too hard for the Lord?"

                Sure enough, the very next year, Sarah held a healthy baby boy in her arms! They named him Isaac, which means "laughter," because God turned her long wait into pure joy.
            """.trimIndent(),
            lifeLesson = "Nothing is too hard for God, even when we have waited a very long time.",
            reflectionQuestion = "What is something you have been waiting and praying for?",
            estimatedMinutes = 3,
            sortOrder = 5
        ),
        CharacterEntity(
            id = 4,
            name = "Isaac & Rebekah",
            title = "A Kindness at the Well",
            testament = "Old Testament",
            era = "Patriarchs",
            bookAndChapter = "Genesis 24",
            additionalRefs = "Genesis 21; Genesis 26",
            summary = "A simple act of kindness brought Isaac and Rebekah together.",
            simpleStory = """
                Isaac grew up as Abraham's promised son. When it was time for Isaac to get married, Abraham sent his trusted helper to find a kind wife from their homeland.

                The helper traveled far with ten thirsty camels. When he reached a water well, he prayed: "God, please show me the right woman. When I ask for a drink, let her offer water to my camels too."

                Before he even finished praying, a young woman named Rebekah came to the well. When he asked for a drink, she smiled and said, "Drink, and I will also draw water for all your camels!"

                Giving water to ten thirsty camels was hard work, but Rebekah did it cheerfully. She went back with the helper and became Isaac's loving wife.
            """.trimIndent(),
            lifeLesson = "Small acts of kindness and hard work can open big doors in life.",
            reflectionQuestion = "How can you show extra kindness to someone today without being asked?",
            estimatedMinutes = 3,
            sortOrder = 4
        ),
        CharacterEntity(
            id = 5,
            name = "Jacob",
            title = "The Dreamer of the Ladder",
            testament = "Old Testament",
            era = "Patriarchs",
            bookAndChapter = "Genesis 28",
            additionalRefs = "Genesis 25; Genesis 32; Genesis 33",
            summary = "Jacob ran away from home, but God met him in a dream and stayed with him.",
            simpleStory = """
                Jacob made a big mistake. He tricked his older brother Esau, and Esau got very angry. Jacob had to run away from home all alone.

                One night, Jacob was tired and scared. He used a hard stone as a pillow and fell asleep under the stars. In his dream, he saw a giant ladder reaching all the way up to heaven, with angels going up and down!

                At the top of the ladder, God spoke to Jacob: "I am with you, and I will watch over you wherever you go."

                Jacob woke up amazed. He realized that even when he was far from home and had made mistakes, God had not left him. Years later, Jacob came home and made peace with his brother.
            """.trimIndent(),
            lifeLesson = "No matter how far we run or what mistakes we make, God is ready to meet us and help us change.",
            reflectionQuestion = "Is there someone you need to make peace with, just like Jacob did with Esau?",
            estimatedMinutes = 4,
            sortOrder = 5
        ),
        CharacterEntity(
            id = 6,
            name = "Joseph",
            title = "From the Pit to the Palace",
            testament = "Old Testament",
            era = "Patriarchs",
            bookAndChapter = "Genesis 37",
            additionalRefs = "Genesis 39; Genesis 41; Genesis 45",
            summary = "Joseph's brothers sold him, but God used him to save thousands of lives.",
            simpleStory = """
                Joseph's father gave him a beautiful, colorful coat. This made his older brothers very jealous. One day, they threw Joseph into a deep hole and sold him to travelers going far away to Egypt.

                In Egypt, Joseph was put in jail even though he did nothing wrong. But Joseph never stopped trusting God. God gave Joseph the special gift of understanding dreams.

                When the king of Egypt had a scary dream about seven years of plenty followed by seven years of hunger, Joseph explained it. The king was so impressed that he made Joseph the second-most powerful leader in Egypt!

                Joseph saved up food for seven years. When hunger came, his own brothers came to Egypt begging for food. Instead of getting even, Joseph hugged them, forgave them, and saved his whole family.
            """.trimIndent(),
            lifeLesson = "God can turn even the hardest, most unfair situations into something good.",
            reflectionQuestion = "How does Joseph's story help you when something unfair happens to you?",
            estimatedMinutes = 5,
            sortOrder = 6
        ),
        CharacterEntity(
            id = 7,
            name = "Moses",
            title = "The Leader Who Parted the Sea",
            testament = "Old Testament",
            era = "Exodus & Law",
            bookAndChapter = "Exodus 14",
            additionalRefs = "Exodus 2; Exodus 3; Exodus 20",
            summary = "God used a shy shepherd named Moses to lead His people to freedom.",
            simpleStory = """
                When Moses was a baby, his mother hid him in a basket on the river to keep him safe. A princess found him and raised him in the palace!

                Later, Moses ran away and became a quiet shepherd in the desert. One day, he saw a bush on fire—yet the bush did not burn up! God spoke from the bush: "Moses, go back to Egypt and tell the king to let My people go."

                Moses was scared and said he could not speak well, but God promised to help him. After ten big miracles, the king finally let God's people leave.

                At the Red Sea, the king's army chased them. Moses stretched out his wooden stick, and God blew a strong wind that split the sea into two walls of water! Everyone walked across on dry ground to freedom.
            """.trimIndent(),
            lifeLesson = "You do not have to feel strong or brave on your own—God's power works through you.",
            reflectionQuestion = "What is something you feel too shy or weak to do that God might be asking you to try?",
            estimatedMinutes = 5,
            sortOrder = 7
        ),
        CharacterEntity(
            id = 8,
            name = "Joshua",
            title = "The Brave Commander",
            testament = "Old Testament",
            era = "Exodus & Law",
            bookAndChapter = "Joshua 6",
            additionalRefs = "Joshua 1; Joshua 3",
            summary = "Joshua led the people into the Promised Land with courage and obedience.",
            simpleStory = """
                After Moses passed away, Joshua became the new leader. God told him, "Be strong and very brave. I will be with you everywhere you go."

                The first big city in their way was Jericho, which had huge, thick stone walls. How could they ever get inside? God gave Joshua a very unusual plan.

                "March around the city once a day for six days," God said. "On the seventh day, march around seven times, blow the trumpets, and shout!"

                Joshua and the people obeyed. They did not use swords or ladders. On the seventh day, when they shouted, the giant walls of Jericho came tumbling flat down!
            """.trimIndent(),
            lifeLesson = "True courage means trusting God's plan even when it looks strange to others.",
            reflectionQuestion = "What 'big wall' in your life do you need God's help to overcome?",
            estimatedMinutes = 4,
            sortOrder = 10
        ),
        CharacterEntity(
            id = 29,
            name = "Rahab",
            title = "The Red Rope of Hope",
            testament = "Old Testament",
            era = "Exodus & Law",
            bookAndChapter = "Joshua 2",
            additionalRefs = "Joshua 6; Hebrews 11",
            summary = "Rahab trusted God and hung a red rope in her window to save her family.",
            simpleStory = """
                Rahab lived in the giant walled city of Jericho. Before Joshua's army marched around the city, Joshua sent two quiet scouts to look inside Jericho.

                When the king's guards came hunting for the scouts, Rahab hid them safely on her flat roof under bundles of straw! She told them, "I have heard how your God parted the Red Sea. I know He is the real God of heaven and earth."

                The scouts promised to keep Rahab and her whole family safe. "Tie this bright red rope in your window," they said, "and bring everyone you love inside your house."

                When the mighty walls of Jericho fell flat, Rahab's home stood safe—and her whole family joined God's people!
            """.trimIndent(),
            lifeLesson = "No matter where you come from, trusting God gives you a brand-new start.",
            reflectionQuestion = "How can you show brave kindness to someone who needs help today?",
            estimatedMinutes = 4,
            sortOrder = 11
        ),
        CharacterEntity(
            id = 9,
            name = "Deborah",
            title = "The Wise Judge Under the Palm Tree",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "Judges 4",
            additionalRefs = "Judges 5",
            summary = "Deborah was a wise leader who helped her people find peace.",
            simpleStory = """
                Deborah was a wise woman who loved God. People came from all over the country to sit with her under a big palm tree and ask for her advice.

                At that time, a mean army with iron chariots was bullying Deborah's people. Deborah called a brave soldier named Barak and told him, "God says it is time to stand up and free the people."

                Barak was nervous and said, "I will only go if you come with me!" So Deborah went with him. God sent a sudden rainstorm that got the enemy's heavy chariots stuck in the mud, and Deborah's people won!
            """.trimIndent(),
            lifeLesson = "God uses wise, brave men and women to stand up for what is right.",
            reflectionQuestion = "How can your words encourage someone else to be brave today?",
            estimatedMinutes = 3,
            sortOrder = 9
        ),
        CharacterEntity(
            id = 10,
            name = "Gideon",
            title = "The Small Army With Big Torches",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "Judges 7",
            additionalRefs = "Judges 6",
            summary = "God showed Gideon that 300 people with God are stronger than thousands.",
            simpleStory = """
                Gideon was hiding in a hole, threshing wheat so enemies would not steal it. Suddenly, an angel appeared and called him a "mighty warrior!" Gideon was surprised because he felt like the weakest person in his family.

                God asked Gideon to lead an army against a huge enemy camp. Gideon gathered 32,000 soldiers. But God said, "That is too many! If you win, you will think you did it yourselves."

                God shrunk the army all the way down to just 300 men! Instead of swords, each man carried a trumpet and a clay jar with a burning torch inside.

                At midnight, they surrounded the enemy camp, smashed their jars, held up their bright torches, and blew their trumpets. The enemy got so confused they ran away!
            """.trimIndent(),
            lifeLesson = "God does not need big numbers or fancy tools—He just needs people who trust Him.",
            reflectionQuestion = "When you feel small or outnumbered, how can you remember Gideon's 300?",
            estimatedMinutes = 4,
            sortOrder = 13
        ),
        CharacterEntity(
            id = 30,
            name = "Samson",
            title = "The Strongest Man Who Learned Where Strength Comes From",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "Judges 16",
            additionalRefs = "Judges 13; Judges 14",
            summary = "Samson had amazing strength from God, and learned that true power comes from trusting Him.",
            simpleStory = """
                Before Samson was even born, an angel told his parents that God would give him extraordinary strength to protect his people. As a special promise to God, Samson never cut his hair.

                Samson grew up so strong he could stop a roaring lion with his bare hands and carry heavy city gates up a hill!

                Sadly, Samson made some careless choices. He trusted a woman named Delilah who kept begging to know the secret of his strength. Finally, he told her, and while he slept, his hair was cut and his enemies captured him.

                In prison, Samson prayed humbly to God again. God forgave him and gave him strength one last time to rescue his people.
            """.trimIndent(),
            lifeLesson = "Our gifts come from God—staying close to Him keeps us strong and wise.",
            reflectionQuestion = "What special gift has God given you, and how can you use it wisely?",
            estimatedMinutes = 4,
            sortOrder = 14
        ),
        CharacterEntity(
            id = 11,
            name = "Ruth",
            title = "The Loyal Friend",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "Ruth 1",
            additionalRefs = "Ruth 2; Ruth 3; Ruth 4",
            summary = "Ruth stayed by her mother-in-law's side and found a new family.",
            simpleStory = """
                Ruth's husband died, leaving her and her older mother-in-law, Naomi, very sad and poor. Naomi decided to walk back to her hometown of Bethlehem and told Ruth to go back to her own family.

                But Ruth loved Naomi deeply. She hugged Naomi and said, "Where you go, I will go. Your people will be my people, and your God will be my God."

                In Bethlehem, Ruth worked hard in the sunny fields picking up leftover grain so they could eat. A kind landowner named Boaz noticed how hard Ruth worked and how well she cared for Naomi.

                Boaz married Ruth, and they had a baby boy. Years later, King David—and even Jesus—came from Ruth's family!
            """.trimIndent(),
            lifeLesson = "Loyalty and kindness to family are precious in God's eyes.",
            reflectionQuestion = "Who in your family or circle needs your loyalty and help this week?",
            estimatedMinutes = 4,
            sortOrder = 15
        ),
        CharacterEntity(
            id = 31,
            name = "Hannah",
            title = "The Mother Who Prayed From Her Heart",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "1 Samuel 1",
            additionalRefs = "1 Samuel 2",
            summary = "Hannah poured out her tears to God in prayer, and God answered with baby Samuel.",
            simpleStory = """
                Hannah wanted a child more than anything, and people teased her because she had no babies. Every year she went to God's house with a heavy, aching heart.

                One day, Hannah stood praying so deeply that her lips moved without a sound and tears rolled down her cheeks. She promised God, "Lord, if you give me a baby boy, I will dedicate him to serve you his whole life."

                God heard Hannah's quiet, honest prayer! Soon she had a baby boy and named him Samuel, which means "God has heard."

                Hannah kept her promise with a joyful song of thanks, and Samuel grew up to be one of the greatest leaders in the Bible.
            """.trimIndent(),
            lifeLesson = "God hears every quiet prayer and cares deeply about our tears.",
            reflectionQuestion = "What is one honest prayer you can share with God today?",
            estimatedMinutes = 3,
            sortOrder = 16
        ),
        CharacterEntity(
            id = 12,
            name = "Samuel",
            title = "The Boy Who Listened to God",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "1 Samuel 3",
            additionalRefs = "1 Samuel 1; 1 Samuel 16",
            summary = "Even as a young boy, Samuel learned to hear God's voice.",
            simpleStory = """
                Samuel lived at God's house, the temple, helping an old priest named Eli. One night, when Samuel was lying down to sleep, he heard a voice call, "Samuel! Samuel!"

                Samuel jumped up and ran to Eli. "Here I am! You called me." But Eli said, "I did not call you. Go back to bed."

                This happened three times! Finally, Eli realized it was God calling the boy. He told Samuel, "Next time, say: Speak, Lord, for your servant is listening."

                When God called again, Samuel answered just like Eli taught him. From that night on, Samuel grew up to be one of God's greatest messengers.
            """.trimIndent(),
            lifeLesson = "You are never too young to listen to God and follow Him.",
            reflectionQuestion = "How can you make quiet time today to listen to God?",
            estimatedMinutes = 3,
            sortOrder = 12
        ),
        CharacterEntity(
            id = 13,
            name = "David",
            title = "The Shepherd Boy Who Became King",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "1 Samuel 17",
            additionalRefs = "1 Samuel 16; 2 Samuel 5; Psalm 23",
            summary = "A young shepherd trusted God to defeat a giant warrior.",
            simpleStory = """
                David was the youngest of eight brothers. His job was to watch his father's sheep out in the green hills. While he watched the sheep, he played his harp and wrote songs to God.

                One day, David brought lunch to his brothers who were soldiers. A giant warrior named Goliath—over nine feet tall!—was shouting at the army, and everyone was terrified.

                David was not afraid. He said, "God helped me protect my sheep from lions and bears. He will help me now." David picked up five smooth stones from a stream and took his sling.

                David ran toward Goliath, spun his sling, and let one stone fly. It hit Goliath right on the forehead, and the giant fell down! David later became Israel's greatest king.
            """.trimIndent(),
            lifeLesson = "God looks at the heart, not at how big or strong you look on the outside.",
            reflectionQuestion = "What 'giant' problem are you facing that you can hand over to God today?",
            estimatedMinutes = 5,
            sortOrder = 13
        ),
        CharacterEntity(
            id = 14,
            name = "Solomon",
            title = "The King Who Asked for Wisdom",
            testament = "Old Testament",
            era = "Judges & Kings",
            bookAndChapter = "1 Kings 3",
            additionalRefs = "1 Kings 4; Proverbs 3",
            summary = "When God offered Solomon anything, he asked for a wise heart.",
            simpleStory = """
                After King David, his son Solomon became king. Solomon was young and knew he had a huge job. One night, God appeared to him in a dream and said, "Ask for anything you want, and I will give it to you."

                Solomon could have asked for mountains of gold, a long life, or victory over enemies. Instead, he said, "Lord, I am like a little child. Please give me a wise heart so I can be a fair and good king."

                God was so pleased with Solomon's unselfish wish that He made Solomon the wisest person in the world—and gave him riches and honor too! People traveled from faraway countries just to hear his wise sayings.
            """.trimIndent(),
            lifeLesson = "Wisdom—knowing what is right and kind—is better than gold or toys.",
            reflectionQuestion = "If God offered you one gift for your character today, what would you ask for?",
            estimatedMinutes = 4,
            sortOrder = 14
        ),
        CharacterEntity(
            id = 15,
            name = "Elijah",
            title = "The Prophet Who Prayed for Fire",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "1 Kings 18",
            additionalRefs = "1 Kings 17; 1 Kings 19",
            summary = "Elijah stood alone for God on Mount Carmel and saw God answer with fire.",
            simpleStory = """
                People had started worshiping fake statues instead of the real God. Elijah stood up on a high mountain and challenged 450 fake prophets.

                "Let us both build an altar with wood and no fire," Elijah said. "The God who answers with fire is the real God!"

                The fake prophets shouted and danced all day, but nothing happened. Then Elijah poured twelve jars of water all over his wood so everyone knew there was no trick. He prayed one simple prayer.

                Suddenly, fire fell from heaven and burned up the wood, the stones, and even the water! Everyone fell to their knees and shouted, "The Lord, He is God!"
            """.trimIndent(),
            lifeLesson = "Even when you feel like the only one standing up for God, God is with you.",
            reflectionQuestion = "Have you ever felt alone in doing what is right? How can Elijah's story encourage you?",
            estimatedMinutes = 4,
            sortOrder = 15
        ),
        CharacterEntity(
            id = 16,
            name = "Elisha",
            title = "The Prophet Who Helped a General",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "2 Kings 5",
            additionalRefs = "2 Kings 2; 2 Kings 4",
            summary = "Elisha's simple message healed a proud army general.",
            simpleStory = """
                Naaman was a famous, rich army general, but he had a painful skin sickness. A young servant girl told him about a prophet of God named Elisha who could help.

                Naaman rode his grand horses and chariots to Elisha's house. Elisha did not even come outside! He sent a helper to say, "Go wash seven times in the Jordan River, and you will be clean."

                Naaman got angry! "That river is muddy! I thought he would wave his hand and do something fancy." He almost rode away sick.

                Thankfully, his helpers gently said, "If he asked you to do something hard, you would do it. Why not try this easy thing?" Naaman humbled himself, dipped seven times in the river, and came out with healthy, smooth skin!
            """.trimIndent(),
            lifeLesson = "Pride can keep us from God's blessings, but humility opens the door to healing.",
            reflectionQuestion = "Is there a simple, good piece of advice you have been too proud to follow?",
            estimatedMinutes = 4,
            sortOrder = 16
        ),
        CharacterEntity(
            id = 17,
            name = "Esther",
            title = "The Brave Queen",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Esther 4",
            additionalRefs = "Esther 2; Esther 5; Esther 7",
            summary = "Queen Esther risked her life to speak up and save her people.",
            simpleStory = """
                Esther was a kind Jewish orphan who was chosen to be the queen of a huge empire. Nobody at the palace knew she was Jewish.

                Soon, a mean official tricked the king into signing a law that would hurt all Jewish people. Esther's cousin Mordecai sent her a message: "Who knows if you were made queen for just a time like this?"

                Anyone who walked into the king's room without being invited could be put to death. Esther was scared, but she asked her friends to pray for three days. Then she put on her royal robes and walked in.

                The king smiled and held out his golden scepter! Esther bravely told the king about the evil plan, and her people were saved.
            """.trimIndent(),
            lifeLesson = "God places us right where we are so we can speak up for others.",
            reflectionQuestion = "Where has God placed you right now where you can help or protect someone?",
            estimatedMinutes = 4,
            sortOrder = 17
        ),
        CharacterEntity(
            id = 18,
            name = "Job",
            title = "The Man Who Never Gave Up on God",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Job 1",
            additionalRefs = "Job 38; Job 42",
            summary = "Even when Job lost everything, he kept trusting God's goodness.",
            simpleStory = """
                Job was a good man who loved God and helped people. He had a big family and many sheep and camels.

                One day, terrible things happened. Job lost his animals, his home, and even his health. He was covered in painful sores and sat in the ashes, crying.

                Job did not understand why this was happening, and he asked God many hard questions. Yet through all his tears, Job refused to turn his back on God.

                Later, God spoke to Job about the wonders of the stars, the oceans, and the animals. Job felt comforted knowing God was in charge. In time, God healed Job and blessed him with twice as much as before.
            """.trimIndent(),
            lifeLesson = "It is okay to ask God hard questions when we are sad—He stays with us in the storm.",
            reflectionQuestion = "When life feels confusing or sad, how can you still talk honestly with God?",
            estimatedMinutes = 4,
            sortOrder = 18
        ),
        CharacterEntity(
            id = 19,
            name = "Isaiah",
            title = "The Messenger Who Said 'Send Me'",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Isaiah 6",
            additionalRefs = "Isaiah 9; Isaiah 53",
            summary = "Isaiah saw God's glory and volunteered to carry His message.",
            simpleStory = """
                Isaiah was a prophet who lived in Jerusalem. One day, he had an amazing vision of God sitting on a high throne, with angels singing, "Holy, holy, holy is the Lord!"

                Isaiah felt small and knew he had made mistakes. An angel touched his lips with a glowing coal and said, "Your sins are forgiven."

                Then Isaiah heard God ask, "Whom shall I send? Who will go for us?"

                Right away, Isaiah raised his hand and said, "Here am I! Send me!" For many years, Isaiah shared God's messages—including promises about Jesus coming as a baby to bring peace.
            """.trimIndent(),
            lifeLesson = "When God forgives us, we can joyfully say 'Here I am!' to help others.",
            reflectionQuestion = "What is one way you can say 'Here I am, send me' to help someone today?",
            estimatedMinutes = 3,
            sortOrder = 25
        ),
        CharacterEntity(
            id = 32,
            name = "Jeremiah",
            title = "The Young Prophet With a Caring Heart",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Jeremiah 1",
            additionalRefs = "Jeremiah 29; Lamentations 3",
            summary = "Jeremiah felt too young to speak for God, but God promised to put His words in his mouth.",
            simpleStory = """
                When God called Jeremiah to be His messenger, Jeremiah was still very young. He nervously told God, "I do not know how to speak! I am just a kid!"

                God smiled and said, "Do not say 'I am only a child.' Go wherever I send you, and do not be afraid, because I am with you to protect you."

                Jeremiah loved his city deeply—so much that he cried when people refused to listen to God. Even in hard times, Jeremiah wrote one of the most hopeful promises in the whole Bible: "God has plans to give you hope and a future."
            """.trimIndent(),
            lifeLesson = "You are never too young or too small for God to use you for something important.",
            reflectionQuestion = "How does knowing God has a hopeful plan for you encourage you today?",
            estimatedMinutes = 3,
            sortOrder = 26
        ),
        CharacterEntity(
            id = 20,
            name = "Daniel",
            title = "Safe in the Lions' Den",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Daniel 6",
            additionalRefs = "Daniel 1; Daniel 3",
            summary = "Daniel kept praying to God, and God shut the lions' mouths.",
            simpleStory = """
                Daniel was a smart, honest helper to the king in Babylon. Other leaders were jealous of Daniel and looked for a way to get him in trouble.

                They knew Daniel prayed to God three times every day. So they tricked the king into making a law: "For thirty days, anyone who prays to anyone except the king will be thrown into the lions' den!"

                Daniel heard about the law, went home, opened his window, and prayed to God just like always. The jealous men caught him and threw him into a deep pit with hungry lions.

                The king could not sleep all night. At sunrise, he ran to the pit and called out, "Daniel, did your God save you?" Daniel answered, "Yes! My God sent His angel to shut the lions' mouths!"
            """.trimIndent(),
            lifeLesson = "Staying faithful to God every day gives us strength when hard tests come.",
            reflectionQuestion = "What good daily habit helps you stay close to God?",
            estimatedMinutes = 4,
            sortOrder = 20
        ),
        CharacterEntity(
            id = 21,
            name = "Jonah",
            title = "The Runaway Inside a Big Fish",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Jonah 1",
            additionalRefs = "Jonah 2; Jonah 3; Jonah 4",
            summary = "Jonah tried to run from God, but God gave him a second chance.",
            simpleStory = """
                God told Jonah, "Go to the big city of Nineveh and tell them to stop doing bad things." Jonah did not want to go! He bought a ticket on a ship sailing the exact opposite way.

                Out on the sea, God sent a huge storm. The waves crashed over the boat. Jonah knew it was his fault and told the sailors to throw him into the water so they would be safe.

                As Jonah sank, God sent a giant fish to swallow him whole! Inside the dark fish belly for three days, Jonah prayed and said he was sorry.

                The fish spat Jonah out onto dry land. God gave Jonah a second chance. This time, Jonah went to Nineveh, and the whole city turned back to God!
            """.trimIndent(),
            lifeLesson = "You cannot run away from God's love, and He is always ready to give second chances.",
            reflectionQuestion = "Have you ever tried to avoid doing something you knew was right?",
            estimatedMinutes = 4,
            sortOrder = 28
        ),
        CharacterEntity(
            id = 33,
            name = "Nehemiah",
            title = "The Builder Who Fixed the City Walls",
            testament = "Old Testament",
            era = "Prophets & Exile",
            bookAndChapter = "Nehemiah 2",
            additionalRefs = "Nehemiah 1; Nehemiah 4; Nehemiah 6",
            summary = "Nehemiah prayed, planned, and rallied families to rebuild Jerusalem's broken walls in 52 days.",
            simpleStory = """
                Nehemiah had a good job serving the king in a faraway palace. One day, he heard sad news: the walls of his home city, Jerusalem, were broken down in piles of stone, leaving the people unsafe.

                Nehemiah did not just complain—he prayed! Then he asked the king for permission to go home and rebuild the walls. The king said yes and even gave him wood and supplies!

                Back in Jerusalem, enemies laughed at them and tried to stop the work. Nehemiah told the families, "Do not be afraid! Remember our great God." Everyone worked side by side—parents, kids, and neighbors.

                In just fifty-two days, the whole city wall stood tall and strong again!
            """.trimIndent(),
            lifeLesson = "Prayer plus teamwork can rebuild even the biggest broken things.",
            reflectionQuestion = "What is something around you that you can help fix or make better with others?",
            estimatedMinutes = 4,
            sortOrder = 29
        ),
        CharacterEntity(
            id = 22,
            name = "Mary",
            title = "The Young Mother of Jesus",
            testament = "New Testament",
            era = "Gospels",
            bookAndChapter = "Luke 1",
            additionalRefs = "Luke 2; John 2",
            summary = "Mary said yes to God's surprising plan to bring Jesus into the world.",
            simpleStory = """
                Mary was a young woman living in a small town called Nazareth. One day, an angel named Gabriel appeared to her and said, "Do not be afraid, Mary! God is very pleased with you."

                The angel told her something amazing: "You will have a baby boy, and you will name him Jesus. He will be God's own Son, and His kingdom will never end!"

                Mary was surprised and a little confused, but she trusted God completely. She said, "I am God's servant. Let it happen just as you said."

                Months later, in a quiet stable in Bethlehem, Mary held baby Jesus in her arms and thanked God for His wonderful gift to the world.
            """.trimIndent(),
            lifeLesson = "Saying 'yes' to God, even when His plan surprises us, brings great joy.",
            reflectionQuestion = "How can you trust God when your plans change unexpectedly?",
            estimatedMinutes = 3,
            sortOrder = 30
        ),
        CharacterEntity(
            id = 34,
            name = "John the Baptist",
            title = "The Voice Getting People Ready for Jesus",
            testament = "New Testament",
            era = "Gospels",
            bookAndChapter = "Matthew 3",
            additionalRefs = "Luke 1; John 1",
            summary = "John lived simply in the desert and pointed everyone straight to Jesus.",
            simpleStory = """
                John was Jesus' older cousin, and he lived a very simple life out in the desert wearing camel-hair clothes and eating wild honey!

                Crowds walked all the way out to the Jordan River to hear John preach. He told people, "Turn back to God! Be kind, share your extra coat and food, and get your hearts ready—someone much greater than me is coming!"

                One day, Jesus Himself walked down to the river to be baptized by John. When Jesus came up out of the water, the sky opened, God's Spirit came down like a gentle dove, and God's voice said, "This is my beloved Son!"

                John was thrilled to point everyone to Jesus and say, "He must become greater, and I must become less."
            """.trimIndent(),
            lifeLesson = "The best kind of leadership points people to Jesus instead of ourselves.",
            reflectionQuestion = "How can your words or actions point someone toward Jesus this week?",
            estimatedMinutes = 4,
            sortOrder = 31
        ),
        CharacterEntity(
            id = 23,
            name = "Jesus",
            title = "The Savior Who Loves Everyone",
            testament = "New Testament",
            era = "Gospels",
            bookAndChapter = "John 3",
            additionalRefs = "Matthew 5; Luke 15; John 14; Luke 24",
            summary = "Jesus taught us how to love, healed the sick, and gave His life for us.",
            simpleStory = """
                Jesus is the center of the whole Bible. He grew up, was baptized, and traveled from town to town teaching people about God's love.

                Jesus welcomed everyone—little children, poor people, sick people, and even people who had made big mistakes. He calmed stormy seas with a word, fed five thousand hungry people with five loaves of bread, and healed blind eyes.

                Jesus taught us to love God and love our neighbors—even our enemies! Because He loved us so much, He died on a cross to take away our sins.

                Three days later, on Easter morning, Jesus rose from the dead! He is alive today and promises to be our friend forever.
            """.trimIndent(),
            lifeLesson = "Jesus loves you more than you can imagine and invites you to follow Him every day.",
            reflectionQuestion = "What is your favorite story about how Jesus showed love to someone?",
            estimatedMinutes = 5,
            sortOrder = 32
        ),
        CharacterEntity(
            id = 35,
            name = "Mary & Martha",
            title = "Choosing Time With Jesus",
            testament = "New Testament",
            era = "Gospels",
            bookAndChapter = "Luke 10",
            additionalRefs = "John 11; John 12",
            summary = "Two sisters welcomed Jesus into their home and learned that listening to Him comes first.",
            simpleStory = """
                Two sisters named Mary and Martha invited Jesus to visit their home for dinner.

                Martha hurried around the kitchen cooking, sweeping, and trying to make everything perfect. Meanwhile, her sister Mary sat right down at Jesus' feet, soaking up every single word He spoke.

                Martha got stressed and asked Jesus, "Lord, don't you care that my sister left me to do all the work? Tell her to help me!"

                Jesus answered gently, "Martha, Martha, you are worried and upset about so many things. Only one thing really matters—and Mary has chosen the best part: spending time with me."
            """.trimIndent(),
            lifeLesson = "Working hard is good, but slowing down to spend quiet time with Jesus matters most.",
            reflectionQuestion = "What busy thing can you pause for 10 minutes today so you can rest with God?",
            estimatedMinutes = 3,
            sortOrder = 33
        ),
        CharacterEntity(
            id = 36,
            name = "Zacchaeus",
            title = "The Short Man in the Sycamore Tree",
            testament = "New Testament",
            era = "Gospels",
            bookAndChapter = "Luke 19",
            additionalRefs = "Luke 15",
            summary = "Zacchaeus climbed a tree just to see Jesus, and Jesus' kindness changed his whole life.",
            simpleStory = """
                Zacchaeus was a rich tax collector who had cheated many people out of their money. Because of that, nobody liked him and he had no friends.

                One day, Jesus walked through Jericho, and a huge crowd packed the street. Zacchaeus was too short to see over everyone's heads! So he ran ahead and climbed right up into a big sycamore tree.

                When Jesus reached the tree, He stopped, looked straight up, and smiled: "Zacchaeus, hurry down! I am coming to your house today!"

                Zacchaeus was so touched by Jesus' love that he promised, "I will give half of everything I own to the poor, and if I cheated anyone, I will pay them back four times as much!"
            """.trimIndent(),
            lifeLesson = "Jesus' kindness has the power to turn a selfish heart into a generous one.",
            reflectionQuestion = "Is there someone who feels left out that you can welcome with kindness today?",
            estimatedMinutes = 4,
            sortOrder = 34
        ),
        CharacterEntity(
            id = 24,
            name = "Peter",
            title = "The Fisherman Who Walked on Water",
            testament = "New Testament",
            era = "Early Church",
            bookAndChapter = "Matthew 14",
            additionalRefs = "Luke 5; John 21; Acts 2",
            summary = "Peter made mistakes, but Jesus forgave him and made him a bold leader.",
            simpleStory = """
                Peter was a loud, energetic fisherman. When Jesus said, "Follow me," Peter dropped his nets right away!

                One windy night on the lake, Jesus came walking on top of the water. Peter called out, "Lord, if it is you, tell me to come to you on the water!" Jesus said, "Come." Peter stepped out of the boat and actually walked on water! When he looked at the big waves, he got scared and started sinking, but Jesus reached out and caught him.

                Later, when Jesus was arrested, Peter got scared and lied, saying he did not know Jesus. Peter cried bitterly.

                After Jesus rose from the dead, He cooked breakfast on the beach for Peter and forgave him completely. Peter went on to lead thousands of people to Jesus!
            """.trimIndent(),
            lifeLesson = "Keep your eyes on Jesus, and remember that He forgives you when you fall.",
            reflectionQuestion = "What distracts you from keeping your eyes on Jesus?",
            estimatedMinutes = 4,
            sortOrder = 35
        ),
        CharacterEntity(
            id = 37,
            name = "Stephen",
            title = "The Helper With a Shining Face",
            testament = "New Testament",
            era = "Early Church",
            bookAndChapter = "Acts 7",
            additionalRefs = "Acts 6",
            summary = "Stephen served the poor with joy and forgave even the people who hurt him.",
            simpleStory = """
                In the early church, Stephen was chosen to make sure hungry widows and families had enough food every day. He was full of wisdom, kindness, and God's Spirit.

                Some angry leaders did not like Stephen talking about Jesus and put him on trial. Even in danger, Stephen's face looked peaceful—just like an angel!

                Stephen boldly told the whole story of God's faithfulness from Abraham to Jesus. When the angry crowd threw stones at him, Stephen looked up, saw Jesus standing in heaven, and prayed, "Lord, please forgive them!"

                Stephen's brave love planted a seed in a young man watching nearby—a man named Saul, who later became the apostle Paul!
            """.trimIndent(),
            lifeLesson = "Serving others humbly and forgiving people shows the world what Jesus is like.",
            reflectionQuestion = "How can you respond with peace and grace when someone is unkind to you?",
            estimatedMinutes = 4,
            sortOrder = 36
        ),
        CharacterEntity(
            id = 25,
            name = "Paul",
            title = "From Enemy to Messenger",
            testament = "New Testament",
            era = "Early Church",
            bookAndChapter = "Acts 9",
            additionalRefs = "Acts 16; Philippians 4; 1 Corinthians 13",
            summary = "A bright light on the road changed Paul's life forever.",
            simpleStory = """
                Before he was called Paul, his name was Saul. He hated followers of Jesus and tried to put them in jail.

                One day, while walking to Damascus, a blinding light from heaven flashed around him! He fell to the ground and heard a voice: "Saul, why are you hurting me? I am Jesus."

                Saul was blind for three days. A kind believer named Ananias prayed for him, and Saul's eyes opened! He was completely changed.

                Now called Paul, he traveled thousands of miles by foot and by boat to tell the whole world about Jesus' love. He wrote many letters that are now books in our New Testament!
            """.trimIndent(),
            lifeLesson = "Nobody is too far gone for Jesus to change their heart.",
            reflectionQuestion = "How has knowing Jesus changed the way you treat other people?",
            estimatedMinutes = 4,
            sortOrder = 37
        ),
        CharacterEntity(
            id = 38,
            name = "Barnabas",
            title = "The Son of Encouragement",
            testament = "New Testament",
            era = "Early Church",
            bookAndChapter = "Acts 11",
            additionalRefs = "Acts 4; Acts 9; Acts 13",
            summary = "Barnabas believed in people when everyone else was afraid of them.",
            simpleStory = """
                Barnabas was so kind and cheerful that his friends gave him a nickname that meant "Son of Encouragement"! When people in the church were poor, Barnabas sold a piece of land to help feed them.

                After Paul started following Jesus, everyone was still scared of him because of his past. But Barnabas walked right up, put his arm around Paul, and introduced him to the church as a real friend.

                Later, when a young helper named Mark made a mistake and quit a trip early, Barnabas gave Mark a second chance too—and Mark later wrote the Gospel of Mark!
            """.trimIndent(),
            lifeLesson = "One encouraging friend who believes in people can change the world.",
            reflectionQuestion = "Who can you encourage or give a second chance to today?",
            estimatedMinutes = 3,
            sortOrder = 38
        ),
        CharacterEntity(
            id = 39,
            name = "Priscilla & Aquila",
            title = "The Tentmakers Who Taught About Jesus",
            testament = "New Testament",
            era = "Early Church",
            bookAndChapter = "Acts 18",
            additionalRefs = "Romans 16; 1 Corinthians 16",
            summary = "A husband-and-wife team opened their home and workshop to teach others about Jesus.",
            simpleStory = """
                Priscilla and Aquila were a married couple who sewed strong tents for a living. When Paul arrived in their city of Corinth, they invited him to stay in their home and work right beside them!

                Everywhere they moved, they turned their living room into a warm, welcoming church where neighbors could eat together and learn about Jesus.

                One day they heard a talented speaker named Apollos who loved God but did not yet know the whole story of Jesus. Instead of embarrassing him in public, Priscilla and Aquila kindly invited him home and gently explained God's way even more clearly.
            """.trimIndent(),
            lifeLesson = "God uses everyday work and welcoming homes to share His love.",
            reflectionQuestion = "How can you use your everyday skills or home to bless someone else?",
            estimatedMinutes = 3,
            sortOrder = 39
        ),
        CharacterEntity(
            id = 40,
            name = "Timothy",
            title = "The Young Leader Who Never Let Age Stop Him",
            testament = "New Testament",
            era = "Early Church",
            bookAndChapter = "2 Timothy 1",
            additionalRefs = "1 Timothy 4; Acts 16",
            summary = "Taught by his mother and grandmother, young Timothy became a brave pastor.",
            simpleStory = """
                Timothy grew up learning Bible stories from his mother, Eunice, and his grandmother, Lois. When Paul met young Timothy, he saw how much everyone respected Timothy's kind heart.

                Paul invited Timothy to travel with him and later asked him to lead a big church. Timothy sometimes felt shy and nervous because he was much younger than many people in the church.

                Paul wrote him a famous letter to cheer him on: "Do not let anyone look down on you because you are young! Set an example in how you speak, how you live, how you love, and how you trust God."
            """.trimIndent(),
            lifeLesson = "You do not have to wait until you are older to be a shining example of love and faith.",
            reflectionQuestion = "In what one way—words, kindness, or faith—can you be a good example today?",
            estimatedMinutes = 3,
            sortOrder = 40
        ),
        CharacterEntity(
            id = 26,
            name = "John",
            title = "The Friend Who Saw Heaven",
            testament = "New Testament",
            era = "Revelation",
            bookAndChapter = "Revelation 21",
            additionalRefs = "John 13; 1 John 4; Revelation 22",
            summary = "John wrote about God's love and saw a vision of God's forever home.",
            simpleStory = """
                John was one of Jesus' closest friends. He loved to write about how much God loves us: "God is love."

                When John was very old, he was sent to a rocky island called Patmos. There, Jesus gave him an amazing vision of the future—the book of Revelation!

                John saw a brand-new heaven and a brand-new earth. He saw a beautiful city where God Himself lives with His people.

                Best of all, John wrote: "God will wipe every tear from their eyes. There will be no more sadness, no more crying, and no more pain." That is the happy ending of the whole Bible!
            """.trimIndent(),
            lifeLesson = "No matter how hard today feels, God's story ends with joy, peace, and no more tears.",
            reflectionQuestion = "What are you most looking forward to about God's forever home?",
            estimatedMinutes = 4,
            sortOrder = 40
        )
    ).mapIndexed { index, character ->
        character.copy(sortOrder = index + 1)
    }
}
