package com.scripturepath.app.data.learning

internal object NewTestamentLearningData {
    val packs: List<HeroLearningPack> = listOf(
        HeroLearningPack(
            characterId = 22,
            memoryVerseRef = "Luke 1:38",
            memoryVerseText = "Mary said, \"Behold, the servant of the Lord; let it be done to me according to your word.\"",
            connectedHeroIds = listOf(23, 34, 26, 31),
            quiz = listOf(
                QuizQuestion(
                    question = "Which angel appeared to Mary in Nazareth to announce that she would bear Jesus?",
                    options = listOf("Michael", "Gabriel", "Raphael", "Uriel"),
                    correctIndex = 1,
                    explanation = "In Luke 1:26-31, God sent the angel Gabriel to Nazareth in Galilee to announce that Mary would conceive and bear Jesus."
                ),
                QuizQuestion(
                    question = "Whose home did Mary visit in the hill country of Judea shortly after the angel's message?",
                    options = listOf("Her relative Elizabeth", "Anna the prophetess", "Martha of Bethany", "Mary Magdalene"),
                    correctIndex = 0,
                    explanation = "In Luke 1:39-41, Mary hurried to visit Elizabeth, the mother of John the Baptist, whose unborn child leaped for joy at Mary's greeting."
                ),
                QuizQuestion(
                    question = "Into whose care did Jesus entrust Mary while He was on the cross?",
                    options = listOf("Simon Peter", "Joseph of Arimathea", "The disciple John", "James His brother"),
                    correctIndex = 2,
                    explanation = "In John 19:26-27, Jesus told Mary and the beloved disciple John to care for one another as mother and son, and John took her into his home."
                )
            )
        ),
        HeroLearningPack(
            characterId = 34,
            memoryVerseRef = "John 1:29",
            memoryVerseText = "The next day, he saw Jesus coming to him, and said, \"Behold, the Lamb of God, who takes away the sin of the world!\"",
            connectedHeroIds = listOf(23, 22, 15, 19),
            quiz = listOf(
                QuizQuestion(
                    question = "In which river did John baptize people who came to repent of their sins?",
                    options = listOf("The Euphrates River", "The Nile River", "The Jordan River", "The Kishon River"),
                    correctIndex = 2,
                    explanation = "Matthew 3:5-6 and Mark 1:5 record that crowds from Jerusalem and Judea confessed their sins and were baptized by John in the Jordan River."
                ),
                QuizQuestion(
                    question = "Which Old Testament prophet's words did John quote to describe himself as a voice crying in the wilderness?",
                    options = listOf("Isaiah", "Jeremiah", "Ezekiel", "Daniel"),
                    correctIndex = 0,
                    explanation = "In John 1:23, John quoted Isaiah 40:3, calling himself the voice of one crying in the wilderness to make straight the way of the Lord."
                ),
                QuizQuestion(
                    question = "What did John say about his own role compared to Jesus in John 3:30?",
                    options = listOf(
                        "I will lead Israel beside Him",
                        "We share equal authority",
                        "My ministry has only begun",
                        "He must increase, but I must decrease"
                    ),
                    correctIndex = 3,
                    explanation = "In John 3:30, John humbly rejoiced in Jesus's growing ministry, declaring, \"He must increase, but I must decrease.\""
                )
            )
        ),
        HeroLearningPack(
            characterId = 23,
            memoryVerseRef = "John 14:6",
            memoryVerseText = "Jesus said to him, \"I am the way, the truth, and the life. No one comes to the Father, except through me.\"",
            connectedHeroIds = listOf(22, 34, 24, 26),
            quiz = listOf(
                QuizQuestion(
                    question = "In which town was Jesus born, fulfilling the prophecy of Micah 5:2?",
                    options = listOf("Nazareth", "Bethlehem", "Capernaum", "Hebron"),
                    correctIndex = 1,
                    explanation = "Matthew 2:1-6 and Luke 2:4-7 record that Jesus was born in Bethlehem of Judea, the city of David, fulfilling Micah 5:2."
                ),
                QuizQuestion(
                    question = "What was Jesus's first recorded miracle in the Gospel of John?",
                    options = listOf(
                        "Turning water into wine at Cana",
                        "Feeding five thousand people",
                        "Walking on the Sea of Galilee",
                        "Healing a man born blind"
                    ),
                    correctIndex = 0,
                    explanation = "In John 2:1-11, Jesus turned six stone water jars into choice wine at a wedding in Cana of Galilee, revealing His glory to His disciples."
                ),
                QuizQuestion(
                    question = "After rising from the dead, where did Jesus commission His disciples to make disciples of all nations?",
                    options = listOf(
                        "The temple courtyard in Jerusalem",
                        "The shore of the Dead Sea",
                        "A mountain in Galilee",
                        "The synagogue in Nazareth"
                    ),
                    correctIndex = 2,
                    explanation = "In Matthew 28:16-20, the eleven disciples met the risen Jesus on a mountain in Galilee, where He gave them the Great Commission."
                )
            )
        ),
        HeroLearningPack(
            characterId = 35,
            memoryVerseRef = "Luke 10:41-42",
            memoryVerseText = "Jesus answered her, \"Martha, Martha, you are anxious and troubled about many things, but one thing is needed. Mary has chosen the good part, which will not be taken away from her.\"",
            connectedHeroIds = listOf(23, 26),
            quiz = listOf(
                QuizQuestion(
                    question = "In which village near Jerusalem did Mary, Martha, and their brother Lazarus live?",
                    options = listOf("Emmaus", "Cana", "Nain", "Bethany"),
                    correctIndex = 3,
                    explanation = "John 11:1 identifies Bethany as the village of Mary, Martha, and their brother Lazarus, about two miles from Jerusalem."
                ),
                QuizQuestion(
                    question = "What did Jesus declare to Martha before raising Lazarus from the tomb?",
                    options = listOf(
                        "I am the bread of life",
                        "I am the resurrection and the life",
                        "I am the good shepherd",
                        "I am the light of the world"
                    ),
                    correctIndex = 1,
                    explanation = "In John 11:25, Jesus comforted Martha with the words, \"I am the resurrection and the life. He who believes in me will still live, even if he dies.\""
                ),
                QuizQuestion(
                    question = "How did Mary of Bethany honor Jesus shortly before His crucifixion?",
                    options = listOf(
                        "She anointed His feet with costly perfume",
                        "She wove a linen robe for Him",
                        "She donated two copper coins at the temple",
                        "She prepared the Passover upper room"
                    ),
                    correctIndex = 0,
                    explanation = "In John 12:3, Mary poured pure spikenard perfume on Jesus's feet and wiped them with her hair, filling the house with its fragrance."
                )
            )
        ),
        HeroLearningPack(
            characterId = 36,
            memoryVerseRef = "Luke 19:10",
            memoryVerseText = "For the Son of Man came to seek and to save that which was lost.",
            connectedHeroIds = listOf(23, 3),
            quiz = listOf(
                QuizQuestion(
                    question = "In which city did Zacchaeus live and serve as a chief tax collector?",
                    options = listOf("Capernaum", "Caesarea", "Jericho", "Tiberias"),
                    correctIndex = 2,
                    explanation = "Luke 19:1-2 tells us that Jesus entered Jericho and met Zacchaeus, a wealthy chief tax collector."
                ),
                QuizQuestion(
                    question = "What did Zacchaeus do so he could see Jesus over the crowd?",
                    options = listOf(
                        "He stood on the city wall",
                        "He climbed a sycamore tree",
                        "He hired men to clear a path",
                        "He watched from a rooftop terrace"
                    ),
                    correctIndex = 1,
                    explanation = "Because Zacchaeus was short in stature, Luke 19:4 says he ran ahead and climbed a sycamore tree along the road Jesus was taking."
                ),
                QuizQuestion(
                    question = "What restitution did Zacchaeus promise if he had cheated anyone?",
                    options = listOf(
                        "To pay back the exact amount",
                        "To pay back twice as much",
                        "To pay back three times as much",
                        "To pay back four times as much"
                    ),
                    correctIndex = 3,
                    explanation = "In Luke 19:8, Zacchaeus pledged to give half his goods to the poor and restore fourfold to anyone he had defrauded."
                )
            )
        ),
        HeroLearningPack(
            characterId = 24,
            memoryVerseRef = "Matthew 16:16",
            memoryVerseText = "Simon Peter answered, \"You are the Christ, the Son of the living God.\"",
            connectedHeroIds = listOf(23, 26, 25, 38),
            quiz = listOf(
                QuizQuestion(
                    question = "What was Peter's occupation before Jesus called him to become a fisher of men?",
                    options = listOf("Fisherman", "Tax collector", "Carpenter", "Tentmaker"),
                    correctIndex = 0,
                    explanation = "Matthew 4:18-19 shows Simon Peter and his brother Andrew casting a net into the Sea of Galilee as fishermen when Jesus called them."
                ),
                QuizQuestion(
                    question = "How many times did Peter deny knowing Jesus before the rooster crowed?",
                    options = listOf("Once", "Twice", "Three times", "Seven times"),
                    correctIndex = 2,
                    explanation = "In Luke 22:54-62 and John 18:15-27, Peter denied knowing Jesus three times, just as Jesus had foretold, and later Jesus restored him threefold in John 21."
                ),
                QuizQuestion(
                    question = "In Acts 10, to which Roman centurion's household did God send Peter to preach the gospel to the Gentiles?",
                    options = listOf("Julius", "Cornelius", "Sergius Paulus", "Claudius Lysias"),
                    correctIndex = 1,
                    explanation = "In Acts 10:1-48, after a vision in Joppa, Peter visited Cornelius in Caesarea, and the Holy Spirit fell on the Gentile believers there."
                )
            )
        ),
        HeroLearningPack(
            characterId = 37,
            memoryVerseRef = "Acts 7:59-60",
            memoryVerseText = "They stoned Stephen as he called out, saying, \"Lord Jesus, receive my spirit!\" He kneeled down, and cried with a loud voice, \"Lord, don't hold this sin against them!\"",
            connectedHeroIds = listOf(23, 25, 24, 7),
            quiz = listOf(
                QuizQuestion(
                    question = "Why was Stephen originally chosen by the Jerusalem church alongside six other men?",
                    options = listOf(
                        "To build a new meeting hall",
                        "To oversee the daily food distribution to widows",
                        "To carry letters to Antioch",
                        "To translate Scripture into Greek"
                    ),
                    correctIndex = 1,
                    explanation = "In Acts 6:1-6, the apostles had the congregation choose seven Spirit-filled men, starting with Stephen, to ensure Greek-speaking widows were cared for fairly."
                ),
                QuizQuestion(
                    question = "What did Stephen see when he looked up into heaven at the end of his trial before the Sanhedrin?",
                    options = listOf(
                        "A ladder reaching to heaven",
                        "A chariot of fire",
                        "Seven golden lampstands",
                        "Jesus standing at the right hand of God"
                    ),
                    correctIndex = 3,
                    explanation = "Acts 7:55-56 records that Stephen, full of the Holy Spirit, gazed into heaven and saw the glory of God and Jesus standing at God's right hand."
                ),
                QuizQuestion(
                    question = "Which future apostle stood by guarding the cloaks of the witnesses who stoned Stephen?",
                    options = listOf("Saul of Tarsus", "Barnabas of Cyprus", "Matthias", "James the Less"),
                    correctIndex = 0,
                    explanation = "Acts 7:58 and 8:1 note that the witnesses laid their garments at the feet of a young man named Saul, who approved of Stephen's execution."
                )
            )
        ),
        HeroLearningPack(
            characterId = 25,
            memoryVerseRef = "Philippians 4:13",
            memoryVerseText = "I can do all things through Christ, who strengthens me.",
            connectedHeroIds = listOf(23, 38, 39, 40),
            quiz = listOf(
                QuizQuestion(
                    question = "On the road to which city did the risen Jesus appear to Saul in a blinding light?",
                    options = listOf("Antioch", "Corinth", "Damascus", "Ephesus"),
                    correctIndex = 2,
                    explanation = "In Acts 9:1-6, Saul was traveling to Damascus to arrest believers when a light from heaven flashed around him and Jesus spoke to him."
                ),
                QuizQuestion(
                    question = "Who was imprisoned with Paul in Philippi when an earthquake shook the prison doors open at midnight?",
                    options = listOf("Barnabas", "Silas", "Apollos", "Titus"),
                    correctIndex = 1,
                    explanation = "Acts 16:25-34 recounts Paul and Silas praying and singing hymns in the Philippian jail before an earthquake led to the jailer's conversion."
                ),
                QuizQuestion(
                    question = "What trade did Paul practice to support himself during parts of his missionary ministry?",
                    options = listOf("Tentmaking", "Silversmithing", "Carpentry", "Fishing"),
                    correctIndex = 0,
                    explanation = "Acts 18:1-3 states that Paul worked as a tentmaker in Corinth alongside Aquila and Priscilla."
                )
            )
        ),
        HeroLearningPack(
            characterId = 38,
            memoryVerseRef = "Acts 11:23-24",
            memoryVerseText = "When he had come, and had seen the grace of God, he was glad. He exhorted them all, that with purpose of heart they should remain near to the Lord. For he was a good man, and full of the Holy Spirit and of faith.",
            connectedHeroIds = listOf(25, 24, 23),
            quiz = listOf(
                QuizQuestion(
                    question = "What does the name Barnabas, given to Joseph of Cyprus by the apostles, mean?",
                    options = listOf(
                        "Man of peace",
                        "Servant of the law",
                        "Voice of truth",
                        "Son of encouragement"
                    ),
                    correctIndex = 3,
                    explanation = "Acts 4:36 explains that the apostles named Joseph \"Barnabas,\" which means \"Son of Encouragement,\" after he generously sold a field to help believers in need."
                ),
                QuizQuestion(
                    question = "How did Barnabas help Saul when the Jerusalem disciples were still afraid of him?",
                    options = listOf(
                        "He brought Saul to the apostles and vouched for him",
                        "He hid Saul in his house in Cyprus",
                        "He paid Saul's bail to the Roman governor",
                        "He sent Saul directly to Rome"
                    ),
                    correctIndex = 0,
                    explanation = "In Acts 9:26-27, Barnabas took Saul to the apostles and testified about how Saul had seen the Lord and preached boldly in Damascus."
                ),
                QuizQuestion(
                    question = "In which city did Barnabas and Paul teach for a full year, where the disciples were first called Christians?",
                    options = listOf("Ephesus", "Thessalonica", "Antioch", "Berea"),
                    correctIndex = 2,
                    explanation = "Acts 11:25-26 records that Barnabas brought Saul to Antioch, where they taught many people for a year and believers were first called Christians."
                )
            )
        ),
        HeroLearningPack(
            characterId = 39,
            memoryVerseRef = "Romans 16:3-4",
            memoryVerseText = "Greet Prisca and Aquila, my fellow workers in Christ Jesus, who for my life laid down their own necks, to whom not only I give thanks, but also all the assemblies of the Gentiles.",
            connectedHeroIds = listOf(25, 40),
            quiz = listOf(
                QuizQuestion(
                    question = "Why had Aquila and Priscilla recently moved from Italy to Corinth when Paul met them?",
                    options = listOf(
                        "A famine struck central Italy",
                        "Emperor Claudius ordered all Jews to leave Rome",
                        "Paul invited them to lead the church in Corinth",
                        "They were shipwrecked near Athens"
                    ),
                    correctIndex = 1,
                    explanation = "Acts 18:2 notes that Aquila and Priscilla had recently arrived in Corinth from Italy because Claudius had commanded all Jews to depart from Rome."
                ),
                QuizQuestion(
                    question = "Which eloquent preacher from Alexandria did Priscilla and Aquila invite aside to explain the way of God more accurately?",
                    options = listOf("Tychicus", "Epaphras", "Philemon", "Apollos"),
                    correctIndex = 3,
                    explanation = "In Acts 18:24-26, after hearing Apollos preach in Ephesus while knowing only John's baptism, Priscilla and Aquila explained the way of God to him more accurately."
                ),
                QuizQuestion(
                    question = "What shared craft connected Priscilla, Aquila, and Paul in Corinth?",
                    options = listOf("Tentmaking", "Purple cloth dyeing", "Pottery", "Shipbuilding"),
                    correctIndex = 0,
                    explanation = "Acts 18:3 records that Paul stayed and worked with Aquila and Priscilla in Corinth because by trade they were all tentmakers."
                )
            )
        ),
        HeroLearningPack(
            characterId = 40,
            memoryVerseRef = "1 Timothy 4:12",
            memoryVerseText = "Let no man despise your youth; but be an example to those who believe, in word, in your way of life, in love, in spirit, in faith, and in purity.",
            connectedHeroIds = listOf(25, 39, 38),
            quiz = listOf(
                QuizQuestion(
                    question = "Who were the grandmother and mother whom Paul praised for passing sincere faith down to Timothy?",
                    options = listOf(
                        "Lydia and Phoebe",
                        "Naomi and Ruth",
                        "Lois and Eunice",
                        "Elizabeth and Mary"
                    ),
                    correctIndex = 2,
                    explanation = "In 2 Timothy 1:5, Paul recalled the sincere faith that first lived in Timothy's grandmother Lois and his mother Eunice."
                ),
                QuizQuestion(
                    question = "From which region did Paul recruit Timothy on his second missionary journey?",
                    options = listOf("Lystra and Derbe", "Philippi and Berea", "Crete and Cyprus", "Corinth and Athens"),
                    correctIndex = 0,
                    explanation = "Acts 16:1-3 tells us Paul met Timothy at Derbe and Lystra, where the local believers spoke highly of him, and invited him to join the mission."
                ),
                QuizQuestion(
                    question = "In which major city did Paul leave Timothy to guard sound doctrine and guide the church?",
                    options = listOf("Rome", "Ephesus", "Jerusalem", "Damascus"),
                    correctIndex = 1,
                    explanation = "In 1 Timothy 1:3, Paul reminded Timothy that he had urged him to stay in Ephesus to instruct certain people not to teach false doctrine."
                )
            )
        ),
        HeroLearningPack(
            characterId = 26,
            memoryVerseRef = "1 John 4:19",
            memoryVerseText = "We love him, because he first loved us.",
            connectedHeroIds = listOf(23, 24, 22, 34),
            quiz = listOf(
                QuizQuestion(
                    question = "What nickname did Jesus give to John and his brother James, the sons of Zebedee?",
                    options = listOf(
                        "Pillars of Fire",
                        "Watchmen of Galilee",
                        "Keepers of the Net",
                        "Sons of Thunder"
                    ),
                    correctIndex = 3,
                    explanation = "In Mark 3:17, Jesus named James and John \"Boanerges,\" which means \"Sons of Thunder.\""
                ),
                QuizQuestion(
                    question = "On which island was John exiled when he received the visions recorded in the book of Revelation?",
                    options = listOf("Cyprus", "Patmos", "Crete", "Malta"),
                    correctIndex = 1,
                    explanation = "Revelation 1:9 records that John was on the island called Patmos because of the word of God and the testimony of Jesus."
                ),
                QuizQuestion(
                    question = "Besides the Gospel of John and Revelation, how many New Testament letters are attributed to John?",
                    options = listOf("One", "Two", "Three", "Five"),
                    correctIndex = 2,
                    explanation = "John is traditionally credited with three epistles (1 John, 2 John, and 3 John) that emphasize truth, love, and fellowship with God."
                )
            )
        )
    )
}
