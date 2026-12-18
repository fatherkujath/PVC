package com.rork.pinevalleychurch.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.filled.Woman
import com.rork.pinevalleychurch.data.model.ChurchEvent
import com.rork.pinevalleychurch.data.model.EventCategory
import com.rork.pinevalleychurch.data.model.Ministry
import com.rork.pinevalleychurch.data.model.PrayerRequest
import com.rork.pinevalleychurch.data.model.ServeTeam
import com.rork.pinevalleychurch.data.model.StaffMember
import java.util.Calendar

object SampleData {

    val staff: List<StaffMember> = listOf(
        StaffMember(
            id = "1",
            name = "Scott & Carrie Kujath",
            role = "Senior Pastors",
            bio = "Scott and Carrie, our senior pastors, returned to Bayfield from California in 2001 when God called them to pastor Pine Valley Church. Pastor Scott approaches life and ministry with a strong focus on relationships. He is passionate about missions and is personally active encouraging and equipping people in their calling for ministry to reach the world.\n\nScott and Carrie have been married over 37+ years, as well as having served 35+ years in full-time ministry. Together they share in the love and nurture of four fabulous sons and four wonderful daughters-in-law who love and serve the Lord, as well as four beautiful grandchildren. Scott and Carrie love people and are grateful for the blessing of an amazing heritage. Scott also serves as the Divisional Superintendent of the Four Corners, serving the Foursquare churches in Southwest Colorado.",
            email = "office@pinevalleychurch.org",
            section = "Staff"
        ),
        StaffMember(
            id = "2",
            name = "Shawn & Kit O'Reilly",
            role = "Associate Pastor",
            bio = "Shawn gave his life to Jesus over 50 years ago. He and his wife, Kit, have been married for 50 years. They have three children, two daughters-in-law, one adopted daughter, several foster children, and six grandchildren. Shawn and Kit have owned several businesses over the years.\n\nShawn served as a senior pastor in Durango for eight years and has recently become a licensed minister with the Foursquare Church. He and Kit have served with Youth With A Mission, both as students and staff in Kona, Hawaii. Shawn's passions include Bible teaching, evangelism and missions. He also enjoys outdoor activities such as cycling, skiing, rock climbing and rafting with his wife, children and grandchildren.\n\nCall the Church Office to Connect with Shawn.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "3",
            name = "Jill Shocklee",
            role = "Children's Pastor",
            bio = "Jill joined the staff in 2016 as the Elementary After School Program Director and now serves as the Children's Pastor. Her long history of volunteering with children has given her a genuine heart for kids. She loves teaching God's awesomeness on a \"kid\" level. Jill's focus is on kids from birth to 5th grade, but also loves to work with pre-teens, teens and family ministry. She believes that raising kids in the church is more than just dropping them off in a classroom on Sunday's, but should encompass the week that involves conversations that draw families closer together and closer to God.\n\nJill and her husband, Zeke, have 4 amazing kid's themselves and are blessed to have been able to raise them in such a beautiful community. If you have any questions about our children's programs at Pine Valley, please don't hesitate to get in touch with her.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "4",
            name = "Andy & Anna Kujath",
            role = "Youth Pastors",
            bio = "Andy and Anna have been married since June 2022 and soon after they took over as the youth pastors at Pine Valley. Andy has lived in Bayfield almost his whole life since his parents moved here in 2001. Andy moved away to attend Grand Canyon University and moved back to Bayfield in 2017 and has been working at the Church since then. Anna will claim Virginia as home. She made her way out to Colorado to pursue a master's degree in social work from the University of Denver. Andy and Anna met while Andy was in Denver visiting family. Both Andy and Anna have always felt a call and God's pull on their lives to be in full time ministry. Andy has been full time ministry since 2019.\n\nAnna joined Pine Valley part time in 2022 working with the youth but has recently been asked to become full time staff to also work with the ladies' ministries and pastoral care here at Pine Valley. Both Andy and Anna have a passion for our next generation. They have a desire for kids to each have their own personal relationship with Jesus. Their approach to ministry is to be present in kids' lives by attending as many events as they can and making sure each kid they come across feels loved and welcomed. But most importantly making sure every child they interact with knows that there is a so much more to this life when they are in relationship with Jesus.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "5",
            name = "Lauren Grumke",
            role = "Pre-K Director",
            bio = "Lauren was born and raised in Durango, and grew up attending Pine Valley Church. After living in Missouri for a number of years as a High school teacher, she and her husband Ethan moved to Colorado in 2021. They welcomed their first son in December of 2021, and are expecting their second baby this upcoming February. Together they have 3 dogs, 3 cats, and are going to begin breeding Golden Retrievers this summer! Lauren loves living in the community she grew up in and is so grateful to be able to serve in the church that raised her.\n\nLauren is the Pre K Director for Pine Valley Church. Her background in education, and her love of babies has made her feel right at home in this role. She loves getting to serve parents who are navigating first time parenthood, or families that have lots of littles running around. Getting to love on the babies while their Mom and Dad are getting their cups filled in church is a highlight of the job. She is excited for the opportunity to learn about each family's needs, and come alongside to support in whatever capacity she can.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "6",
            name = "Julie Pope",
            role = "Administrator",
            bio = "Julie was born and raised in Colorado. Julie and her husband Greg, were married in 1990 and after having moved all around the country, they were excited to settle in Bayfield in 1996. Pine Valley Church has been their church home and family since January of 1997! Their three children, now grown and married, were all dedicated and baptized here at Pine Valley Church, and it has been a steadfast and foundational part of their lives.\n\nJulie came on staff in 2016 as Administrator and feels so blessed by God and privileged to serve the church and people that she loves! She has volunteered in various capacities over the years and loves interacting with and serving the people of Pine Valley Church, whom she considers to be family.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "7",
            name = "Mara Kalow",
            role = "Office Manager",
            bio = "Hi! I am the office manager at Pine Valley Church, where I have happily held this role since 2018. It is hard to label it a \"job\" when I genuinely love what I do here. At PVC, we are more than a community; we are a family that deeply loves God and genuinely love people. My aim is to assist you in getting to know Jesus better, and feeling connected to our church family. When I am not immersed in church life, you will find me enjoying the outdoors, or trying to find any animal or kid to love on! Outside of that, I'm passionate about health and wellness, paying extra attention to what goes into and onto my body. Our community is not just special; it is where life-changing relationships unfold, and I'm incredibly grateful to be a part of it. Looking forward to connecting with you soon!",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "8",
            name = "Linda Walter",
            role = "Kitchen Director",
            bio = "Linda is a native of this area and was raised in Ignacio on her family property. She's been married to Larry for 50 years. They have three children, and 7 grandchildren. Linda operated a home daycare for nineteen years while raising their children. She later worked at a guest ranch for pastors and missionaries where she served in various capacities. One area was the planning and serving of meals for pastor's seminars.\n\nShe came on staff in 2016, when she first started cooking for the After School Program. Linda's passion is serving both her personal and PVC family not only through food but with love and encouragement.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "9",
            name = "Terry Prothero",
            role = "Production & Technical Director",
            bio = "Terry provides the behind the scenes glue at Pine Valley Church. He joined our staff in 2004. Terry's media career started in 1980 doing video post-production work at a Youth With A Mission base in Solvang California. Since then, his bag of media skills just keeps growing.\n\nTerry is currently an active member in the AES (Audio Engineering Society), which keeps him on the cutting edge. As an engineer, musician or producer. What ever media forms he works with, it is truly with the heart of an artist.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "10",
            name = "Lisa Prothero",
            role = "Pastor of Music & Worship",
            bio = "Lisa came to Colorado with her husband, Terry, and their family in 2000, and soon began to share her love of worship with PVC as a volunteer in worship ministry. Since 2006 she has had the opportunity to be a part of the church staff.\n\nThrough the years she has witnessed a new generation of worshipers step into their calling to lead, being privileged to lead alongside worship leaders of varying ages, including her own children. It is a privilege to worship the Lord together as He builds up His church for such a time as this.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "11",
            name = "Larry Burns",
            role = "Chaplain",
            bio = "Larry and his wife Charlene moved to Bayfield in 2020 after retiring from a 40-year aerospace career. They have been married for 37+ years and have two grown children.\n\nLarry has always sought to take the church outside of the church and Foursquare Chaplaincy has been the ideal mechanism to realize this. Larry has served the US Air Force Auxiliary (Civil Air Patrol) Chaplain Corps for over 26 years and is currently the CAP Chaplain serving the Wing, and all Groups and Squadrons of the Civil Air Patrol in New Mexico. Charlene volunteered for 23 years as a peer counselor. She loves prayer ministry and is looking forward to being part of Stephen's Ministry.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "14",
            name = "Dan Kinney",
            role = "Maintenance",
            bio = "Dan is a long-term local of this area, living in La Plata County for 63 years. He is married to Camy and they have 3 kids and 10 grandchildren. Dan handles all the maintenance for Pine Valley Church and he enjoys the challenge of fixing things and being able to help out. The Lord has blessed him cows and property to keep them on and he enjoys working on the farm.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "15",
            name = "Clara Johnson",
            role = "Administrative Assistant",
            bio = "Hi. My name is Clara and I'm originally from Germany. I met my husband Blake in YWAM Perth in Australia and decided to move to Durango in 2011 after we got married. We've been living in Bayfield since 2015. We have 4 wonderful children. At PVC I work as an administrative assistant, which brings me much joy. I love building relationships and being part of a church that loves to give to their community and to people all over the world. I have a big heart for missions as my parents were missionaries in Congo until I was 5. After my DTS in Australia I went to Bible school for 3 years in Germany where my focus was on missions. I love spending time with my family, traveling and trying lots of different types of food.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "16",
            name = "Matthew Prothero",
            role = "Music Director",
            bio = "Matthew has faithfully served as Music Director since 2019, helping not only to put together worship week in and week out, but to create a church-wide culture that brings glory and praise to God. He loves to do this on and off the stage, and encourages others to do the same.\n\nWorking alongside his mom and dad—Lisa and Terry Prothero—Matthew has learned the ins-and-outs of the technical side of worship, including: putting teams together, directing and scheduling the band, and working to create a culture of excellence that eliminates distractions, with the intention of people entering God's presence more easily. Matthew's heart is first and foremost to honor God in all that he does, whether on the platform of a stage or in the quiet of his room. He hopes that, in this, he will be a vessel of delight to be used by God to bless the whole church.",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "17",
            name = "Claudia Benzie",
            role = "Cleaning",
            bio = "Hello, my name is Claudia Benzie. I've been married to my husband Richard for 35 years. We moved to Bayfield in 1990. We have two beautiful children, Karly and Dustin. I attended Pine Valley Church in its beginning at the bank building under Pastor Bob & Eleanor, becoming a member in 1996. I sat on the first church council in 1996, also having the honor to be on the building project team of the new PVC, where we are today. Benzie Concrete poured all the concrete, working with other church members and trades.\n\nIn the past, I've spent years volunteering with our youth program and going on mission trips with them. Among council, I am serving on the mission board and intercessor prayer team. I also have a cleaning business and was asked in 2012 if I would take on the cleaning of the church and I am still cleaning it!\n\nWhen you don't find me at the church, I love being home doing projects, listening to worship music, watering my plants and trees, or slipping down to the pond to paddleboard with Richard and our dog Lulu. I truly know Pine Valley has been my church home from the ground up. To serve and honor the Lord!",
            email = null,
            section = "Staff"
        ),
        StaffMember(
            id = "c1",
            name = "Gordon Allen",
            role = "Council Member",
            bio = "Bio coming soon.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c2",
            name = "Joe Ball",
            role = "Council Member",
            bio = "Joe grew up in Durango and is a veterinarian of 40 years, who practiced equine/large animal medicine for over 20 years and is still practicing small animal medicine part time at Bayfield Animal Hospital.\n\nJoe also has leadership experience in owning his own veterinary practice for 10 years in Durango CO, and is active in the Pine Valley Church, currently serving on the church council. Joe also is active in the church after school program and coordinator of the Handyman Ministry as a community outreach. Joe met his wife, Kelly at a Wise Guys luncheon and they got married in Sept 2023. Together they cofounded Victory Youth Ranch, a no cost nonprofit equine ministry for hurting kids which opened April 2025. Joe has a heart of service for Jesus, Pine Valley Church, and the community.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c3",
            name = "Keegan Cook",
            role = "Council Member",
            bio = "Bio coming soon.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c4",
            name = "Jerry Fleener",
            role = "Council Member",
            bio = "I was born along time ago, 1952, in a place far, far away, Decatur, IL. Thankfully when my parents left Illinois in 1960, they took me with them. We had just watched the movie How the West Was Won, so west we went. Our wagon train deposited us in Colorado Springs, where we lived until 1968. Then moving to Durango where I graduated from Durango High School. I have a signed diploma somewhere. The remainder of my education was self learned. Some people call it the school of hard knocks. I consider my post graduate education as a life long learning experience, I'm still learning. I have had many years in the construction trade industry. Part of which was a 27 year stint at La Plata Electric from where I retired in 2019. Since then I have been focusing a large part of my time finishing my home. My first wife is deceased and Ruthanne and I have now been married for 22+ years. We have 5 kids between us and 13 grandkids.\n\nI accepted Jesus and was baptized when I was about 10, but tried to walked away for several years. God didn't give up on me, and I recommitted my life to Jesus Christ in June, 1993 and was re-baptized. I came to Pine Valley Church in 2000, because of the loving spirit I needed and which the church members provided. I previously served on our church council for 4 years. And now I have the honor and responsibility of serving again.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c5",
            name = "Donna Gomez",
            role = "Council Member",
            bio = "Hello, I'm Donna Gomez and I am honored to have been selected to serve on the Church Council at Pine Valley Foursquare Church. My husband, Mike, and I have been a part of Pine Valley Foursquare for over 15 years and love the people and relationships. The most important aspects of being in this body of believers is that it is Bible-based and seeing the love of Jesus in those in leadership. I have served in various capacities at Pine Valley Foursquare, and currently help with screens and ushering.\n\nMike and I have been married 47 years, have 2 children and six grandchildren. I am employed with Hilltop House Community Corrections, and enjoy ranching with my husband, camping, hunting, and doing things with my family along with many other interests.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c6",
            name = "Richard Hillyer",
            role = "Council Member",
            bio = "Richard has been married to his wife, Laura, for 32 years and they live in Bayfield. They have 2 kids and 2 grandkids and love sports as a family. Richard has been a part of Pine Valley Church for close to 20 years now and serves as an usher, on security, and previously on the council. Additionally, he is one of the guys that can be found faithfully clearing our parking lot when it snows.\n\nAdditionally, he works full-time at Southwest Ag/4Corners trailer in his family owned business. He loves to go camping and doing off road exploring in the whole 4 Corners region. He loves our church family and our community and is honored to serve.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c7",
            name = "Susie Ruybal",
            role = "Council Member",
            bio = "Susie Ruybal and her husband Tom live in Ignacio and have 3 kids and 9 grandchildren. Tom and Susie have attended PVC for 20 years and served in many areas as greeters, on the security team and getting their baby snuggles in the nursery. Susie feels very blessed to serve on the church council and is currently in her 7th year (off and on) of service.\n\nSusie recently retired from Ignacio Middle School after being there for 24 years. In her spare time, she loves to spend time with her grandchildren, working in her yard and garden, camping and hunting.",
            email = null,
            section = "Church Council"
        ),
        StaffMember(
            id = "c8",
            name = "Laura Siner",
            role = "Council Member",
            bio = "Laura moved from California to Colorado in 2008 and started attending Pine Valley Church in 2013. She met her husband Doug Siner at church in 2021 and they were married in June 2023. They both have a passion for serving the church body together in many areas including prayer ministries.\n\nIn business, Laura has been a Certified Public Accountant for almost thirty years and owns her own part-time practice in Bayfield, Colorado. She has a passion for serving non-profit, faith-based organizations and churches in her practice. She has volunteered as a treasurer for many non-profits and churches over the last 35 years and enjoys bringing her business knowledge and skills into the church environment. As a former University Professor, she also enjoys teaching and currently leads Pine Valley Church's Corporate Intercession small group.\n\nBetween Laura and Doug, they have a blended family with 3 daughters, 4 granddaughters and 2 grandsons. They enjoy spending time with their families, remote camping with their 2 dogs, hiking, snowshoeing, gardening and participating in living history events.",
            email = null,
            section = "Church Council"
        )
    )

    val ministries: List<Ministry> = listOf(
        Ministry("m1", "Children's Ministry", Icons.Filled.ChildCare, "Sunday Kids Church (birth–5th grade) during both services. Wednesday After-School Program (K–5th), 4:00–6:30 PM with snacks, games, worship, crafts, dinner, and lessons. Bayfield school kids can ride the bus directly to church.", "970-884-7196 x17"),
        Ministry("m2", "Youth Ministry", Icons.AutoMirrored.Filled.DirectionsRun, "Led by Pastors Andy & Anna Kujath, our youth ministry helps middle and high school students build a foundation of faith through community, worship, and the Word.", null),
        Ministry("m3", "Women's Ministry", Icons.Filled.Woman, "Women of all ages connecting through Bible studies, events, and authentic friendships as they grow in their walk with Christ.", null),
        Ministry("m4", "Men's Ministry", Icons.Filled.Man, "Men gathering for fellowship, accountability, and spiritual growth through studies, breakfasts, and outdoor activities.", null),
        Ministry("m5", "Small Groups", Icons.Filled.Group, "Life-giving community happens in small groups. Find a group that fits your schedule and interests.", null),
        Ministry("m6", "Coffee Shop", Icons.Filled.Coffee, "Our coffee shop is open before and after Sunday services — a great place to connect with others over a warm drink.", null),
        Ministry("m7", "Kitchen Ministry", Icons.Filled.Restaurant, "Our kitchen team prepares meals for the After-School Program, funerals, and special events, serving our community with love through food.", null),
        Ministry("m8", "Handyman Ministry", Icons.Filled.Build, "Skilled volunteers helping church members and community neighbors with home repairs and maintenance projects.", null),
        Ministry("m9", "Healing Ministry", Icons.Filled.Healing, "A team dedicated to praying for healing and wholeness, believing in the power of God to restore and renew.", null),
        Ministry("m10", "Missions", Icons.Filled.Public, "Our missions team meets monthly to discuss and invest in global missions support, partnering with workers around the world to share the Gospel.", null),
        Ministry("m11", "Outreach", Icons.Filled.VolunteerActivism, "Serving our community through wood delivery to the elderly, widowed, and single parents, as well as meal delivery for families in need.", null),
        Ministry("m12", "Pickleball", Icons.Filled.SportsTennis, "Join us for fellowship and fun on the court! A great way to stay active and connect with others in the church family.", null),
        Ministry("m13", "Security Team", Icons.Filled.Shield, "A trained team stationed at strategic entry points with radio communication. Includes healthcare providers for medical triage, keeping our church family safe.", null),
        Ministry("m14", "Stephen Ministries", Icons.Filled.AutoAwesome, "Trained lay caregivers providing one-to-one Christ-centered care to people experiencing life challenges such as grief, divorce, illness, or job loss.", null)
    )

    val serveTeams: List<ServeTeam> = listOf(
        ServeTeam("1", "Worship Team", Icons.Filled.MusicNote, "Lead the congregation in worship through music, vocals, and tech.", 3),
        ServeTeam("2", "Greeting Team", Icons.Filled.WavingHand, "Be the first friendly face visitors see on Sunday morning.", 5),
        ServeTeam("3", "Kids Ministry", Icons.Filled.ChildCare, "Help create a fun, safe environment for kids to learn about Jesus.", 4),
        ServeTeam("4", "Youth Ministry", Icons.AutoMirrored.Filled.DirectionsRun, "Mentor and walk alongside the next generation of believers.", 2),
        ServeTeam("5", "Tech Team", Icons.Filled.Computer, "Run sound, lighting, and livestream for Sunday services.", 2),
        ServeTeam("6", "Hospitality", Icons.Filled.Coffee, "Prepare coffee, snacks, and create a welcoming environment.", 3),
        ServeTeam("7", "Outreach", Icons.Filled.Public, "Serve the Bayfield community through local mission projects.", 8),
        ServeTeam("8", "Prayer Team", Icons.Filled.AutoAwesome, "Pray for the church, community, and individuals during services.", 6)
    )

    val prayerRequests: List<PrayerRequest> = listOf(
        PrayerRequest("p1", "Maria S.", "Please pray for my mother who is going through cancer treatment. She is staying strong in her faith but the treatments are hard.", System.currentTimeMillis() - 3600_000L * 2, 24, false),
        PrayerRequest("p2", "Anonymous", "Struggling with anxiety at work. Praying for peace and wisdom to know if I should make a change.", System.currentTimeMillis() - 3600_000L * 8, 18, true),
        PrayerRequest("p3", "The Johnson Family", "We're adopting and the process has been long. Please pray that everything goes smoothly and our child comes home soon.", System.currentTimeMillis() - 3600_000L * 24, 42, false),
        PrayerRequest("p4", "Rick T.", "Starting a new job next week. Thankful for this answered prayer but nervous about the transition.", System.currentTimeMillis() - 3600_000L * 48, 15, false)
    )

    val events: List<ChurchEvent> = listOf(
        ChurchEvent(
            id = "e1",
            title = "Sunday Worship Service",
            description = "Join us for a morning of worship, prayer, and an encouraging Bible-based message with practical takeaways. Services at 8:30 AM and 10:30 AM with Adult Sunday School at 9:00 AM. The 10:30 AM service is livestreamed.",
            date = Dates.nextWeekday(Calendar.SUNDAY, 8, 30),
            endDate = null,
            location = "Pine Valley Church, 1328 County Rd 501, Bayfield",
            imageURL = "https://images.unsplash.com/photo-1438232992991-995b7058bbb3?w=800&h=500&fit=crop",
            category = EventCategory.WORSHIP,
            registrationURL = null,
            buttonText = null
        ),
        ChurchEvent(
            id = "e2",
            title = "Men's Breakfast",
            description = "Men of all ages are invited to gather for a hearty breakfast, fellowship, and a short devotional. Bring a friend!",
            date = Dates.nextWeekday(Calendar.SATURDAY, 7, 30),
            endDate = null,
            location = "Fellowship Hall",
            imageURL = "https://images.unsplash.com/photo-1504754524776-8f4f37790ca0?w=800&h=500&fit=crop",
            category = EventCategory.MEN,
            registrationURL = null,
            buttonText = null
        ),
        ChurchEvent(
            id = "e3",
            title = "Youth Night",
            description = "Middle and high school students — come hang out for games, worship, and a message just for you. Led by Pastors Andy & Anna Kujath. Snacks provided!",
            date = Dates.nextWeekday(Calendar.WEDNESDAY, 18, 30),
            endDate = null,
            location = "Youth Room, Pine Valley Church",
            imageURL = "https://images.unsplash.com/photo-1529156069898-49953e39b3ac?w=800&h=500&fit=crop",
            category = EventCategory.YOUTH,
            registrationURL = null,
            buttonText = null
        ),
        ChurchEvent(
            id = "e4",
            title = "Women's Bible Study",
            description = "Women of all ages and stages gathering to study God's Word and build lasting friendships. All women welcome — whether you've been studying the Bible for years or this is your first time.",
            date = Dates.nextWeekday(Calendar.TUESDAY, 9, 30),
            endDate = null,
            location = "Pine Valley Church",
            imageURL = "https://images.unsplash.com/photo-1529070538774-1843cb3265df?w=800&h=500&fit=crop",
            category = EventCategory.WOMEN,
            registrationURL = null,
            buttonText = null
        ),
        ChurchEvent(
            id = "e5",
            title = "After-School Program",
            description = "Wednesday program for kids K–5th grade, 4:00–6:30 PM. Includes snacks, games, worship, crafts, dinner, and lessons. Bayfield school kids can ride the bus directly to church.",
            date = Dates.nextWeekday(Calendar.WEDNESDAY, 16, 0),
            endDate = null,
            location = "Pine Valley Church Kids Wing",
            imageURL = "https://images.unsplash.com/photo-1559027615-cd4628902d4a?w=800&h=500&fit=crop",
            category = EventCategory.FAMILY,
            registrationURL = null,
            buttonText = null
        ),
        ChurchEvent(
            id = "e6",
            title = "Community Outreach Day",
            description = "We're partnering together to serve our Pine River Valley neighbors — wood delivery for elderly and single parents, meal delivery for families in need, and more.",
            date = Dates.futureDate(14, 9, 0),
            endDate = null,
            location = "Meet at Pine Valley Church",
            imageURL = "https://images.unsplash.com/photo-1488521787991-ed7bbaae773c?w=800&h=500&fit=crop",
            category = EventCategory.COMMUNITY,
            registrationURL = "https://pinevalleychurch.org",
            buttonText = null
        ),
        ChurchEvent(
            id = "e7",
            title = "Missions Sunday",
            description = "Hear stories from our mission partners around the world and learn how you can get involved in global outreach. Our missions team invests in partners sharing the Gospel worldwide.",
            date = Dates.futureDate(28, 10, 30),
            endDate = null,
            location = "Main Sanctuary",
            imageURL = "https://images.unsplash.com/photo-1526778548025-fa2f459cd5c1?w=800&h=500&fit=crop",
            category = EventCategory.MISSIONS,
            registrationURL = null,
            buttonText = null
        )
    )
}
