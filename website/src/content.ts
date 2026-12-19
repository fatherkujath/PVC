// Every word and link on the site lives here, taken from the current pinevalleychurch.com (Dec 2026).

export const church = {
  name: 'Pine Valley Church',
  tagline: 'Passionately Loving God, Genuinely Loving People',
  intro:
    "Pine Valley Church is a place where people can meet Jesus, engage in life-giving community, and everyone is welcome. We believe in creating a space where people can have authentic encounters with Christ, discover their gifts, and use them for God's glory.",
  phone: '(970) 884-7196',
  phoneHref: 'tel:9708847196',
  email: 'admin@pvc4sq.org',
  street: '1328 County Rd 501',
  city: 'Bayfield, CO 81122',
  mailing: 'P.O. Box 740, Bayfield, CO 81122',
  officeHours: 'Monday to Friday, 9:00am to 5:00pm',
  mapsUrl: 'https://www.google.com/maps/search/?api=1&query=Pine+Valley+Church+1328+County+Rd+501+Bayfield+CO+81122',
  mapsEmbed: 'https://www.google.com/maps?q=1328+County+Rd+501,+Bayfield,+CO+81122&output=embed',
  give: 'https://donate.overflow.co/pinevalleychurch/cash',
  churchCenter: 'https://pinevalleychurch.churchcenter.com',
  bibleApp: 'https://www.bible.com/app',
  pvha: 'https://www.pvha.com/',
  pvhaDonate: 'https://pvha.com/donate'
};

export const img = (name: string) => `/images/${name}`;

export const serviceTimes = [
  { label: 'Sunday Services', value: '8:30am & 10:30am', note: 'The 10:30 service is streamed live. About 1 hour 15 minutes.' },
  { label: 'Sunday School', value: '9:00am', note: 'School year, Labor Day to Memorial Day' },
  { label: 'Wednesday After-School', value: '4:00 to 6:00pm', note: 'Kindergarten through 5th grade' },
  { label: 'The Hive (High School)', value: 'Wed 6:30 to 8:30pm', note: '9th to 12th grade youth group' }
];

export const pillars = ['Know God', 'Find Freedom', 'Discover Purpose', 'Make a Difference'];

export const quickLinks = [
  { to: '/connect/im-new', label: "I'm New", body: 'What a Sunday looks like, for you and your kids.' },
  { to: '/sermons', label: 'Sermons', body: 'Catch up on recent messages from Pastor Scott.' },
  { to: '/ministries/small-groups', label: 'Small Groups', body: 'Fifty-plus groups. Find your people.' },
  { to: '/about/contact', label: 'Prayer & Praise', body: "Share a request or tell us what God's done." },
  { to: '/give', label: 'Give', body: 'Partner with what God is doing here and abroad.' },
  { to: '/connect/next-steps', label: 'Next Steps', body: "Wherever you are, there's a next step that fits." }
];

/* ───────────── Story ───────────── */

export const story = [
  {
    year: '1996',
    title: 'Founding',
    body: "Pastors Bob and Eleanor Kujath started Pine Valley Church with about 70 people in Pine River Valley's bank lobby. After pastoring for over 18 years in Durango and 14 years out of ministry, God called them back to southwest Colorado in October 1996."
  },
  { year: '2000', title: 'Our Facility', body: 'The church grew quickly, and in 2000 we dedicated our current facility to the Lord.' },
  { year: '2001', title: 'A New Season', body: 'Pastor Scott and Carrie Kujath joined the staff and took over as pastors of the church.' },
  {
    year: '2005',
    title: 'Growth & Expansion',
    body: "We added much-needed kids' classrooms and a youth room, and we keep being amazed at how God uses this church family to impact our community for Jesus Christ."
  },
  {
    year: 'Today',
    title: 'Looking Forward',
    body: "God has given us a dream of an indoor event center, the Pine Valley Heritage Arena: to bring people closer to Jesus, pass on the valley's western heritage, bless the community, and fund ministry around the world. We're raising funds to build it debt-free."
  }
];

export const testimonial = {
  quote:
    "Pine Valley Church in Bayfield is a church that is spiritually alive. It is grounded in the Bible and preaches life and relationship through Jesus Christ by the power of the Holy Spirit. What a joy to find and be part of.",
  name: 'Gigi Baty'
};

/* ───────────── Beliefs ───────────── */

export const foursquare = {
  intro:
    'Our name reflects the unchanging ministry of Jesus Christ and our mission to declare it worldwide. The four squares represent the four scriptural roles of Jesus.',
  roles: ['Savior', 'Baptizer with the Holy Spirit', 'Healer', 'Soon-Coming King'],
  body:
    "Since Foursquare began, we've stayed true to our doctrine and founding statement of faith. Though ways of doing church may change with time, cultures and contexts, our message remains anchored in God's Word."
};

export const distinctives = [
  { title: 'Kingdom Partnerships', body: 'We work alongside other Christians and churches, holding a collegial spirit and a cooperative posture with those we can partner with in mission.' },
  { title: 'Sound Doctrine', body: 'The Declaration of Faith of the Foursquare Church guides our practice, church polity, and call of believers into the work of the Kingdom.' },
  { title: 'Empowering Leadership', body: "According to God's gifting and calling, we intentionally prepare and release men and women across generations and cultures into all positions of leadership." },
  { title: 'Family Relationships', body: "Relationships are the heart of God's Kingdom. We extend grace to fellow believers through ministry, cooperation and mutual submission." },
  { title: 'Spirit Empowerment', body: 'As a Spirit-filled movement, we minister the Baptism of the Holy Spirit and encourage believers to fully express the gifts of the Spirit.' },
  { title: 'Shared Mission', body: "We focus on multiplying disciples, leaders, churches and movements, holding to God's passion for the lost." }
];

export const tenets = [
  'Jesus Christ is the only Savior. He died for our sins and rose again.',
  'Jesus is the Baptizer in the Holy Spirit, empowering believers for life and ministry.',
  'Jesus is the Healer: physically, emotionally, and spiritually.',
  'Jesus is the Soon-Coming King who will return for His church.',
  'The Bible is the inspired, infallible Word of God and our authority for faith and practice.',
  'Salvation is a free gift, received by grace through faith in Jesus Christ alone.',
  'The Church is the body of Christ, called to make disciples of all nations.'
];

/* ───────────── People ───────────── */

export const seniorPastors = {
  name: 'Scott & Carrie Kujath',
  role: 'Senior Pastors',
  bio: [
    'Scott and Carrie returned to Bayfield from California in 2001 when God called them to pastor Pine Valley Church. Pastor Scott approaches life and ministry with a strong focus on relationships. He is passionate about missions and personally active in encouraging and equipping people in their calling to reach the world.',
    'Scott and Carrie have been married over 37 years and have served more than 35 years in full-time ministry. Together they share in the love of four sons, four daughters-in-law who love and serve the Lord, and four grandchildren. Scott also serves as area pastor for Colorado’s Western Slope in Foursquare’s Central District.'
  ]
};

export const staff: { name: string; role: string; photo?: string }[] = [
  { name: "Shawn & Kit O'Reilly", role: 'Associate Pastor' },
  { name: 'Jill Shocklee', role: "Children's Pastor", photo: 'staff/jill-shocklee.jpg' },
  { name: 'Andy & Anna Kujath', role: 'Youth Pastors', photo: 'staff/andy-anna-kujath.jpg' },
  { name: 'Lisa Prothero', role: 'Pastor of Music & Worship', photo: 'staff/lisa-prothero.jpg' },
  { name: 'Lauren Grumke', role: 'Pre-K Director', photo: 'staff/lauren-grumke.jpg' },
  { name: 'Julie Pope', role: 'Administrator', photo: 'staff/julie-pope.jpg' },
  { name: 'Mara Kalow', role: 'Office Manager', photo: 'staff/mara-kalow.jpg' },
  { name: 'Linda Walter', role: 'Kitchen Director', photo: 'staff/linda-walter.jpg' },
  { name: 'Terry Prothero', role: 'Production & Technical Director', photo: 'staff/terry-prothero.jpg' },
  { name: 'Larry Burns', role: 'Chaplain' },
  { name: 'Dan Kinney', role: 'Maintenance', photo: 'staff/dan-kinney.jpg' },
  { name: 'Clara Johnson', role: 'Administrative Assistant', photo: 'staff/clara-johnson.jpg' },
  { name: 'Ben Prothero', role: 'Creative Arts' },
  { name: 'Claudia Benzie', role: 'Cleaning' }
];

export const council = {
  body: 'Our church council is eight members of the congregation, voted on by the membership, who oversee finances and the facilities the church needs. They counsel the Senior Pastor on major financial commitments and also serve as Elders.',
  members: ['Gordon Allen', 'Joe Ball', 'Keegan Cook', 'Jerry Fleener', 'Donna Gomez', 'Richard Hillyer', 'David Goldthwaite', 'Laura Siner']
};

/* ───────────── Sermons & events ───────────── */

export const sermons = [
  { id: 'cldlFVLNdDY', title: 'Christmas at Pine Valley Church, Part Two', date: 'December 13, 2026' },
  { id: 'aFBplTS34l8', title: 'Christmas at Pine Valley Church: Legacy Sunday', date: 'December 6, 2026' },
  { id: 'ZQuDBhMQrhs', title: 'Thanks-Giving, Part One', date: 'November 22, 2026' },
  { id: 'dO_KSBOdYKE', title: 'Who is God? Part Two', date: 'October 25, 2026' },
  { id: '0ron6BWoyp0', title: 'Who is God? Part One', date: 'October 18, 2026' },
  { id: 'rzpBpw8YK7Y', title: 'Why is the Church Important', date: 'October 11, 2026' },
  { id: '6h76WTuYVV0', title: 'The Jesus That I Know', date: 'October 4, 2026' },
  { id: 'lsmaMdCKY9Q', title: 'The Monday Mandate, Part Two', date: 'September 20, 2026' },
  { id: '5ZausigMEMA', title: 'The Monday Mandate', date: 'September 13, 2026' },
  { id: '27o-fcIh3wE', title: 'Believing for the Miraculous, Part Five', date: 'August 30, 2026' },
  { id: 'tqpBmqtRags', title: 'Believing for the Miraculous, Part Four', date: 'August 23, 2026' },
  { id: 'Chs2lPHhURw', title: 'Believing for the Miraculous, Part Three', date: 'August 16, 2026' },
  { id: 'zYAhenxK54E', title: 'Believing for the Miraculous, Part Two', date: 'August 9, 2026' },
  { id: 'JMjv1T5Uu14', title: 'Believing for the Miraculous, Part One', date: 'August 2, 2026' },
  { id: 'WJYySzLp-5U', title: 'Where is the Power? Part Three', date: 'July 26, 2026' },
  { id: '3fIBdVRvo08', title: 'Where is the Power? Part One', date: 'July 12, 2026' },
  { id: 'PFNMKYafU18', title: 'Have We Forgotten?', date: 'July 5, 2026' },
  { id: 'w84MyY-9Q2Q', title: 'Flourish: A Study of Ephesians, Part Eight', date: 'June 28, 2026' },
  { id: 'DJfqRgFyo94', title: 'Flourish: A Study of Ephesians, Part Five', date: 'June 7, 2026' },
  { id: 'J1Fq1PZWutc', title: 'Flourish: A Study of Ephesians, Part Four', date: 'May 31, 2026' }
];

export const ytThumb = (id: string) => `https://i.ytimg.com/vi/${id}/hqdefault.jpg`;

export const events = [
  { month: 'Dec', day: '24', tag: 'Service', title: 'Christmas Eve Services', when: 'Thursday, December 24', body: 'Celebrate Christmas Eve with two services featuring the Christmas Eve Choir.' },
  { month: 'Dec', day: '27', tag: 'Service', title: 'One Service Sunday', when: 'Sunday, December 27 · 9:30am', body: 'Pine Valley Church will hold one combined Sunday service at 9:30am.' },
  { month: 'Jan', day: '3', tag: 'Prayer', title: '21 Days of Prayer Begins', when: 'January 3 to 23, 2027', body: 'Join the church family for 21 Days of Prayer, January 3 through January 23.' },
  { month: 'Jan', day: '3', tag: 'Youth', title: 'Winter Retreat Registration Deadline', when: 'Sunday, January 3, 2027', body: 'Final day to register online for the 2027 High School Winter Retreat at Sky Ranch Horncreek.' },
  { month: 'Jan', day: '15', tag: 'Youth', title: '2027 High School Winter Retreat', when: 'January 15, 2027 · Sky Ranch Horncreek', body: 'A multi-church winter retreat for 9th to 12th graders with worship, community, and activities.' }
];

/* ───────────── Connect ───────────── */

export const visit = [
  { title: 'Plan your visit', body: 'Two services at 8:30am and 10:30am; the second is streamed live. A service runs about 1 hour 15 minutes.' },
  { title: 'What to expect', body: 'A welcoming atmosphere, powerful live worship, church updates, and a practical, Bible-centered message each week.' },
  { title: 'Kids during service', body: 'Birth to Pre-K during both services, K–5 during the 10:30 service. Check-in is on the north side. Every volunteer is background-checked, and there is a quiet room for nursing moms with the service streamed live.' },
  { title: 'Come as you are', body: "Don't feel like you have to dress up. Most people wear casual clothes, but wear whatever makes you comfortable." },
  { title: 'Arrive a little early', body: 'About 10 minutes early gives you time to park, meet a greeter, and get kids checked in.' },
  { title: 'Stop by the Coffee Shop', body: 'Grab a drink before or after service. Every cup supports our missions fund.' }
];

export const nextSteps = [
  { to: '/connect/know-god', title: 'Know God', body: 'Take the first step into a relationship with Jesus.' },
  { href: 'https://www.bible.com/app', title: 'Read the Bible', body: 'Daily reading plans and resources to grow your faith.' },
  { to: '/connect/baptism', title: 'Baptism', body: 'Publicly declare your decision to follow Christ.' },
  { to: '/connect/growth-track', title: 'Growth Track', body: 'Discover your purpose and become equipped to serve.' },
  { to: '/ministries/small-groups', title: 'Small Groups', body: 'Find community and grow together in life and faith.' },
  { to: '/about/contact', title: 'Baby Dedication', body: 'Dedicate your child and your family to Jesus.' }
];

export const knowGod = [
  { step: 'Realize', body: 'Realize that there is a problem called sin that has separated us from God. Confess that you are a sinner and need His forgiveness.', verse: 'If we confess our sins, he is faithful and just and will forgive us our sins and purify us from all unrighteousness.', ref: '1 John 1:9' },
  { step: 'Believe', body: 'Believe that God sent His Son Jesus as the solution. He died on the cross for our sins, rose from the dead, and is alive today.', verse: "If you declare with your mouth, 'Jesus is Lord,' and believe in your heart that God raised him from the dead, you will be saved.", ref: 'Romans 10:9' },
  { step: 'Accept', body: 'Accept God’s free gift of salvation. We cannot earn it, but we can receive it by believing in who Jesus is and what He did to save us.', verse: 'For it is by grace you have been saved, through faith, and this is not from yourselves, it is the gift of God.', ref: 'Ephesians 2:8' },
  { step: 'Invite', body: 'Invite Jesus into your heart and ask Him to be Lord of your life.', verse: 'Here I am! I stand at the door and knock. If anyone hears my voice and opens the door, I will come in.', ref: 'Revelation 3:20' }
];

export const prayer =
  'Dear Heavenly Father, I know that I am a sinner and need Your forgiveness. I believe that Jesus died for my sins. I want to turn from my sins. I now confess You by faith as my Lord and Savior. In Jesus’ name, Amen.';

export const baptism = {
  why: 'Those who are baptized are following Jesus’ example and obeying His command.',
  whyRefs: 'Matthew 3:16–17 · Matthew 28:18–20',
  symbols: [
    { ref: 'Acts 2:41', body: 'You are a follower of Jesus Christ.' },
    { ref: 'Romans 6:4', body: 'You are beginning a changed life in Christ.' },
    { ref: 'Galatians 3:26–27', body: 'You are part of a new family.' }
  ],
  faq: [
    { q: 'When should I be baptized again?', a: 'Your baptism should have signified becoming a follower of Jesus, beginning a changed life, and uniting with a new family. If your baptism did not reflect this change of life, you should be baptized again.' },
    { q: 'When are children ready?', a: 'Anyone over age 7 who understands what baptism symbolizes and wants to make that public declaration. We encourage parents to partner with PVC Kids and PVC Students.' },
    { q: 'Do you baptize infants?', a: 'PVC does not practice infant baptism. In the New Testament, baptism is a public expression of worship symbolizing new life in Jesus. We offer child dedication and believer’s baptism. To schedule a baby dedication, contact the church office.' }
  ]
};

export const growthTrack = [
  { n: '01', title: 'Become a Member', when: '1st Wednesday of every month', body: 'Connect with Pine Valley Church and learn its beliefs, leadership, church government, finances, and how we intentionally organize the church.' },
  { n: '02', title: 'Discover Your Design', when: '2nd Wednesday of every month', body: 'Dive into your personality, discover your gifts, and begin discovering your purpose and how you can make a difference in the lives of others.' },
  { n: '03', title: 'Develop Your Leadership', when: 'Join the team', body: 'Find out what it means to make a difference with Pine Valley, and connect to opportunities to serve others with your God-given gifts.' }
];
export const growthTrackSignup = 'https://pinevalleychurch.churchcenter.com/groups/small-groups/growth-track';

/* ───────────── Ministries ───────────── */

export type Block =
  | { type: 'text'; eyebrow?: string; title?: string; body: string[] }
  | { type: 'list'; eyebrow?: string; title: string; items: string[]; numbered?: boolean }
  | { type: 'cards'; eyebrow?: string; title: string; items: { title: string; meta?: string; body?: string }[] }
  | { type: 'facts'; items: { label: string; value: string }[] }
  | { type: 'stats'; items: { value: number; suffix?: string; label: string }[] }
  | { type: 'verses'; items: { text: string; ref: string }[] }
  | { type: 'cta'; title: string; body: string; label: string; href: string };

export type Ministry = {
  slug: string;
  name: string;
  group: 'Family' | 'Community' | 'Care' | 'Serve' | 'Vision';
  eyebrow: string;
  summary: string;
  hero?: string;
  verse?: { text: string; ref: string };
  blocks: Block[];
};

const office = `mailto:${church.email}`;

export const ministries: Ministry[] = [
  {
    slug: 'children',
    name: 'PVC Kids',
    group: 'Family',
    eyebrow: 'Loved · Known · Cherished',
    summary: 'Sunday classes from nursery to 4th grade, and a Wednesday after-school program for K–5.',
    verse: { text: 'Let the little children come to me, and do not hinder them, for the kingdom of heaven belongs to such as these.', ref: 'Matthew 19:14' },
    blocks: [
      { type: 'text', body: ['Our children’s programs encourage kids to walk closer with God while experiencing the power of the Holy Spirit and having lots of fun. Our number one priority is that kids know they are loved children of the King, and that He has a unique plan for each of them.'] },
      { type: 'cards', eyebrow: 'Sunday mornings', title: 'Sunday classes', items: [
        { title: 'Nursery', meta: 'Under 2' },
        { title: 'Tod Pod', meta: '2–3 years' },
        { title: 'Bloom Room', meta: '4–5 years, K–1st grade' },
        { title: '2nd–4th Grade', meta: '2nd–4th grade' }
      ] },
      { type: 'facts', items: [
        { label: 'Service times', value: 'Both 8:30am and 10:30am Sunday services' },
        { label: 'Check-in', value: 'PVC Kids check-in center at the north front entrance (single door #17)' },
        { label: 'How check-in works', value: 'Each child gets a name tag listing allergies and a matching number for parent pickup. We text your phone if your child needs you.' }
      ] },
      { type: 'list', eyebrow: 'Wednesdays · 4:00 to 6:00pm', title: 'After-school program (K–5)', items: [
        'Light snack, games, worship, craft, dinner, and a lesson',
        'Kids at Bayfield schools can ride the bus straight from school to the church',
        'Adults are welcome at our free community dinner, 5:30 to 6:15pm (donations accepted)'
      ] },
      { type: 'cta', title: 'Register for after-school', body: 'All volunteers in children’s and youth ministry complete a background check, child-protection training, and the Growth Track.', label: 'Register now', href: 'https://pinevalleychurch.churchcenter.com/registrations/signups/3798432' }
    ]
  },
  {
    slug: 'youth',
    name: 'The Hive',
    group: 'Family',
    eyebrow: 'Middle school & high school',
    summary: 'Whoever you are, wherever you’re from, you’re welcome here.',
    verse: { text: 'As each part does its own special work, it helps the other parts grow, so that the whole body is healthy and growing and full of love.', ref: 'Ephesians 4:16' },
    blocks: [
      { type: 'text', body: ['Just as a beehive works together for the health of the hive, we need one another. Everyone has gifts from God specifically designed for them.'] },
      { type: 'cards', eyebrow: 'When we meet', title: 'Wednesdays', items: [
        { title: 'Middle School After-School', meta: '4:00 to 6:30pm' },
        { title: 'High School Youth Group', meta: '6:30 to 8:30pm' }
      ] },
      { type: 'cta', title: 'Join the Hive', body: 'Register once and you’re set for the year.', label: 'Register now', href: 'https://pinevalleychurch.churchcenter.com/registrations/signups/3525410' }
    ]
  },
  {
    slug: 'men',
    name: "Men's Ministry",
    group: 'Community',
    eyebrow: 'Brotherhood · Strength · Faith',
    hero: 'mens-hero.jpg',
    summary: 'Standing firm, trusting completely, leading courageously.',
    verse: { text: 'Be watchful, stand firm in the faith, act like men, be strong.', ref: '1 Corinthians 16:13' },
    blocks: [
      { type: 'text', title: 'Our mission', body: [
        'Our vision is inspired by Gideon, whom God used with a few faithful men against an army. God is still looking for men willing to stand firm, trust Him completely, and courageously lead.',
        'We raise up men who are spiritually grounded, courageous in their convictions, and committed to living for Christ at home, at work, at church, and in the community. You don’t have to have it all together to belong here, just a willingness to grow.'
      ] },
      { type: 'cards', eyebrow: 'Get involved', title: 'Groups', items: [
        { title: 'Tuesday Morning Bible Study', body: 'A weekly gathering to share life and see it through God’s word.' },
        { title: 'Fellowship Fridays', body: 'Breakfast with Pastor Scott on Friday mornings at Brenda’s Old West Cafe in Bayfield.' },
        { title: 'Handyman Ministry', body: 'Home repairs for seniors, widows, and people with physical limitations.' }
      ] },
      { type: 'cards', eyebrow: 'Mark your calendar', title: 'Annual events', items: [
        { title: 'Men’s Retreat', meta: 'May', body: 'With our region’s Foursquare churches: worship, teaching, hiking, motorsports, and camping in the Canyonlands of Utah. About 100 men and boys.' },
        { title: 'Breakfast & Woodcutting Day', meta: 'November', body: 'We cut, split, and stack firewood for elderly neighbors, single moms, and families in need. Bring a chainsaw or splitter, fuel, gloves, and eye and ear protection.' }
      ] }
    ]
  },
  {
    slug: 'women',
    name: 'Heart to Heart',
    group: 'Community',
    eyebrow: "Women's ministry",
    summary: 'Connecting women in authentic, Christ-like relationships.',
    verse: { text: 'She is clothed with strength and dignity; she can laugh at the days to come.', ref: 'Proverbs 31:25' },
    blocks: [
      { type: 'text', body: ['Heart to Heart connects women with God and one another through Bible study, prayer, small groups and events, for the purpose of building relationships and becoming more Christ-like.'] },
      { type: 'list', numbered: true, eyebrow: 'Get involved', title: 'Activities', items: ['Bible studies, going deeper into God’s Word together', 'Breakfast clubs, casual mornings over coffee', 'Game nights with laughter and fellowship', 'The annual Ladies Retreat, a weekend to refresh', 'A Christmas celebration evening each year'] }
    ]
  },
  {
    slug: 'small-groups',
    name: 'Small Groups',
    group: 'Community',
    eyebrow: 'Community · Connection · Growth',
    summary: 'A church of small groups, not a church with small groups.',
    verse: { text: 'As iron sharpens iron, so one man sharpens another.', ref: 'Proverbs 27:17' },
    blocks: [
      { type: 'text', body: ['Small groups exist to bring people together. We believe God created us to live in relationship with others, so groups are the heartbeat of Pine Valley.'] },
      { type: 'cta', title: 'Lead a group', body: 'Group leaders have completed the Growth Track. Contact the church office to talk through your idea.', label: 'Email the office', href: office }
    ]
  },
  {
    slug: 'missions',
    name: 'Global Missions',
    group: 'Vision',
    eyebrow: 'Across the nations',
    hero: 'missions-hero.jpg',
    summary: 'Educating, equipping, and financing people who are furthering the Kingdom around the world.',
    verse: { text: 'Go everywhere in the world, and tell the Good News to everyone.', ref: 'Mark 16:15' },
    blocks: [
      { type: 'stats', items: [{ value: 19, label: 'Countries' }, { value: 35, label: 'Missionaries' }, { value: 25, suffix: '+', label: 'Supported monthly' }] },
      { type: 'text', body: ['Pine Valley’s Missions Ministry exists to educate, equip, and finance people who are actively furthering the Kingdom of God through global outreach. We support over 25 missionaries monthly, and many other ministries as needs arise.'] },
      { type: 'cards', eyebrow: 'Global reach', title: 'Worldwide partners', items: [
        { title: 'Voice of the Martyrs', body: 'A global ministry partner. Details withheld for safety.' },
        { title: 'Faith Comes By Hearing', body: 'Distributes digital Bibles in hundreds of languages to reach every people group, and supports our military with Bible sticks.' }
      ] }
    ]
  },
  {
    slug: 'outreach',
    name: 'Outreach',
    group: 'Care',
    eyebrow: 'Connect · Serve · Pray',
    summary: 'Always connecting with people: through outreach, mission trips, or simply prayer.',
    blocks: [
      { type: 'cards', eyebrow: 'How we serve', title: 'Outreach ministries', items: [
        { title: 'Stephen Ministry', body: 'One-to-one Christian care for those in a difficult season.' },
        { title: 'Mission Trips', body: 'Short and long-term outreach supporting our missionaries around the world.' },
        { title: 'Prayer & Care', body: 'Ongoing intercession and pastoral care for individuals and families.' }
      ] }
    ]
  },
  {
    slug: 'stephen-ministries',
    name: 'Stephen Ministry',
    group: 'Care',
    eyebrow: 'One-to-one care',
    summary: 'Trained caregivers walking with people through life’s hardest seasons.',
    blocks: [
      { type: 'text', body: ['Stephen Ministry equips lay people to provide one-to-one Christian care to people in the congregation and community who are going through difficulties. It is confidential: who receives care and everything discussed stays private.'] },
      { type: 'list', eyebrow: 'When we help', title: 'Common situations', items: ['Loss of a loved one', 'Hospitalization', 'Divorce or separation', 'Loneliness or discouragement', 'Spiritual crisis', 'Unemployment or a job crisis', 'Terminal or chronic illness', 'Incarceration', 'Birth, adoption, miscarriage, or infertility', 'Relocation', 'Recovery after an accident or disaster'] },
      { type: 'facts', items: [
        { label: 'First step', value: 'Pray about it, then talk with the church’s Stephen Leaders about the next training class.' },
        { label: 'Training', value: '50 hours, spread over several months' },
        { label: 'Next class', value: 'Begins September 30 each year' }
      ] },
      { type: 'cta', title: 'Need care, or want to give it?', body: 'Reach out to the church office and we’ll connect you with a Stephen Leader.', label: 'Email the office', href: office }
    ]
  },
  {
    slug: 'healing-room',
    name: 'Healing Room',
    group: 'Care',
    eyebrow: 'Prayer · Healing · Hope',
    hero: 'healing-room-hero.jpg',
    summary: 'A place to meet the Lord with fellow believers who will stand with you in unity.',
    blocks: [
      { type: 'text', body: ['We stand on God’s Word and believe for your miracle. Your breakthrough is imminent with God on your side. God has a good plan for every believer.'] },
      { type: 'verses', items: [
        { text: 'If two of you agree on earth concerning anything that they ask, it will be done for them by My Father in heaven.', ref: 'Matthew 18:19' },
        { text: 'Bless the Lord, O my soul, and forget not all His benefits: who forgives all your iniquities, who heals all your diseases.', ref: 'Psalm 103:2–3' },
        { text: 'For I know the thoughts that I think toward you, says the Lord, thoughts of peace and not of evil, to give you a future and a hope.', ref: 'Jeremiah 29:11' }
      ] }
    ]
  },
  {
    slug: 'kitchen',
    name: 'Kitchen',
    group: 'Serve',
    eyebrow: 'Cook · Serve · Love',
    summary: 'Meals that bring people together, all year long.',
    blocks: [
      { type: 'stats', items: [{ value: 9000, label: 'Meals served in 2023' }] },
      { type: 'text', body: ['During the school year the kitchen team feeds kids and community members, and cooks for Thanksgiving Dinner, Easter brunch, Soldiers for Jesus, funerals, and staff gatherings. Donations help provide food and supplies.'] },
      { type: 'cta', title: 'Serve in the kitchen', body: 'Led by Linda Walter, Kitchen Director.', label: 'Email to serve', href: office }
    ]
  },
  {
    slug: 'handyman',
    name: 'Handyman',
    group: 'Serve',
    eyebrow: 'Serve · Repair · Bless',
    summary: 'Practical home repairs for seniors, widows, and neighbors with physical limitations.',
    blocks: [
      { type: 'text', body: ['Volunteers help with painting, minor repairs, fixing leaks, and small renovations: a practical way to show care to those who need it most. Donations cover supplies and equipment.'] },
      { type: 'facts', items: [
        { label: 'Open to', value: 'Men and women' },
        { label: 'Skills needed', value: 'At least one of carpentry, electrical, plumbing, tile, or similar' },
        { label: 'Contact', value: `Call the church office at ${church.phone}` }
      ] }
    ]
  },
  {
    slug: 'pickleball',
    name: 'Pickleball',
    group: 'Community',
    eyebrow: 'Sunday nights',
    summary: 'Fellowship and pickleball every Sunday evening. All skill levels welcome.',
    blocks: [
      { type: 'facts', items: [
        { label: 'Mon to Sat', value: '7am to dusk' },
        { label: 'Sunday', value: 'Noon to dusk' },
        { label: 'Sunday Night Pickleball', value: 'Courts reserved 6:30pm to dusk' }
      ] },
      { type: 'list', numbered: true, eyebrow: 'Play smart', title: 'Court rules', items: [
        'The church may close the courts for church functions and special events.',
        'Play at your own risk; the courts are slippery when wet.',
        'Wear non-marking court shoes.',
        'Help keep the courts clean.',
        'No loud music; respect our neighbors.',
        'Practice good sportsmanship.',
        'No smoking or vaping.',
        'With 8 or more waiting, rotate the next 4 players in after each game.',
        'No food, coolers, bags, or seats on the courts. Non-glass drinks are fine.',
        'No animals, bikes, scooters, skateboards, or skates on the courts.'
      ] },
      { type: 'cta', title: 'Sign up to play', body: 'Join the Sunday Night Pickleball group on Church Center.', label: 'Sign up', href: 'https://pinevalleychurch.churchcenter.com/groups/small-groups/sunday-night-pickleball' }
    ]
  },
  {
    slug: 'pvha',
    name: 'Pine Valley Heritage Arena',
    group: 'Vision',
    eyebrow: 'Faith · Heritage · Community',
    summary: 'An indoor event center rooted in faith, family, and western heritage.',
    blocks: [
      { type: 'text', body: ['We want to provide meaningful, faith-centered experiences rooted in family values and the traditions of western heritage, blessing our local community and supporting global missions. A place where people of all ages can connect with Jesus, celebrate our heritage, and leave inspired to make a difference.'] },
      { type: 'list', numbered: true, eyebrow: 'Our vision', title: 'Four purposes', items: [
        'Bring people closer to Jesus by experiencing God’s presence in a non-traditional way',
        'Pass the community’s western heritage from generation to generation',
        'Bless the community through a local event center',
        'Help fund ministry projects around the world by hosting events'
      ] },
      { type: 'cta', title: 'Building debt-free', body: 'We’re in the fundraising stage. Help bring this vision to life.', label: 'Visit pvha.com', href: 'https://www.pvha.com/' }
    ]
  }
];

export const ministryGroups: Ministry['group'][] = ['Family', 'Community', 'Care', 'Serve', 'Vision'];

export const smallGroups = [
  'Adult Sunday School', 'Biblical Foundations Class', 'Bridge the Gap', 'Chosen by Jesus', 'Coffee Shop Volunteers', 'Corporate Intercession Prayer Group',
  'Creative Worship', 'Defending Your Faith: Parents & Teens', "Durango Men's Group", 'Elementary After-School Program', 'Financial Peace', 'First Thursday Prayer & Praise',
  'God Loves You Just the Way You Are', 'GriefShare', 'Growth Track', 'Habits of the Household', 'Healing Rooms', 'Heart to Heart Women’s Events', 'Ignacio Home Fellowship',
  'Israel Unveiled', 'JH After-School (6th–8th)', "Let's Talk About Intimacy", 'Meal Train Ministry', "Men's Fellowship Fridays", "Men's Tuesday Morning Bible Study",
  'Mom Set Free', 'Multitude of Counselors', 'Off-Road Enthusiasts', 'Pagosa Iron Sharpens Iron', 'Prayer Bible (Create Your Own)', 'Prayers for Prodigals', 'Praying Out Mysteries',
  'PVC Handyman Ministry', "PVC Men's Ministry Group", 'Relaxed', 'SH Early Arrival', 'Single Ladies Social', 'SonSeekers', "Standing on God's Word", 'Sunday Night Pickleball',
  'The Hive SH Youth Group', 'The Millennial Reign of Christ', 'Thrive', 'Thursday Prayer Warriors', 'Trinity Ranch Gathering', 'Victory Youth Ranch', 'Wise Guys and Gals',
  "Women's Bible Study", 'Young Adults (HS seniors to 25)'
];

export const serveTeams = [
  { title: 'Kitchen', body: 'Provide meals that bring people together and support ministries across our church and community.', to: '/ministries/kitchen' },
  { title: 'Handyman', body: 'Use your skills to help neighbors with practical home repairs and projects.', to: '/ministries/handyman' },
  { title: 'Coffee Shop', body: 'Serve coffee and help create a warm, welcoming space before and after services.', to: '/ministries/coffee-shop' },
  { title: 'Stephen Ministry', body: 'Trained caregivers walking with people through life’s challenges.', to: '/ministries/stephen-ministries', soon: true },
  { title: 'Healing Room', body: 'A safe place to receive prayer for healing in body, soul, and spirit.', to: '/ministries/healing-room', soon: true },
  { title: 'Pickleball', body: 'Casual, all-skill-level pickleball nights to connect and have fun.', to: '/ministries/pickleball' },
  { title: 'PVHA', body: 'Pine Valley Heritage Arena, a vision for community, sport, and ministry.', to: '/ministries/pvha' },
  { title: 'Basketball Courts', body: 'A future space for recreation, outreach, and bringing people together.', soon: true }
];

/* ───────────── Coffee shop ───────────── */

export const coffee = {
  hours: '8:15 to 10:30am (summer hours)',
  where: 'North side of the building',
  note: 'Cash or card. All proceeds go to the missions fund.',
  menu: [
    { section: 'Hot', items: [['Americano', 'Donation'], ['Espresso', 'Donation'], ['Hot Chocolate', '$2'], ['Hot Tea', '$2'], ['Steamers', '$2']] },
    { section: 'Cold', items: [['Iced Caramel Macchiato', '$4'], ['Iced Latte', '$3.50'], ['Iced Mocha', '$4']] },
    { section: 'Specialty', items: [['Breve', '$3'], ['Caffe con Leche', '$4'], ['Cappuccino', '$4'], ['Caramel Macchiato', '$4'], ['Cortado', '$3'], ['Latte', '$3.50'], ['Mocha', '$4'], ['White Chocolate Mocha', '$4'], ['Spiced Chai', '$3'], ['Spiced Vanilla Chai', '$3'], ['Spiced Apple Cider', '$2.50']] },
    { section: 'Snacks & beans', items: [['Almond Chocolate Biscotti', '$1'], ['Stroopwafel', '$1'], ['Protein Bar', '$1.50'], ['Whole Bean Coffee, 1 lb', '$18']] }
  ],
  flavors: ['Vanilla', 'Hazelnut', 'Peppermint', 'Irish Cream', 'Toasted Marshmallow', 'Caramel', 'Butter Rum', 'Pumpkin Spice', 'Amaretto', 'Chocolate', 'White Chocolate'],
  sugarFree: ['French Vanilla', 'Caramel', 'Irish Cream', 'Salted Caramel']
};
