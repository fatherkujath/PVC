export type NavItem = { to: string; label: string; note?: string };
export type NavGroup = { label: string; to?: string; items?: NavItem[] };

export const nav: NavGroup[] = [
  {
    label: 'About',
    items: [
      { to: '/about/who-we-are', label: 'Who We Are', note: 'Our heart and our story since 1996' },
      { to: '/about/what-we-believe', label: 'What We Believe', note: 'Rooted in the Foursquare Gospel' },
      { to: '/about/leadership', label: 'Leadership & Staff', note: 'The people who serve Pine Valley' },
      { to: '/about/contact', label: 'Contact', note: 'Directions, office hours, prayer' }
    ]
  },
  {
    label: 'Connect',
    items: [
      { to: '/connect/im-new', label: "I'm New", note: 'Plan your first Sunday' },
      { to: '/connect/next-steps', label: 'Next Steps', note: 'Find the step that fits you' },
      { to: '/connect/know-god', label: 'Know God', note: 'Start a relationship with Jesus' },
      { to: '/connect/baptism', label: 'Baptism', note: 'Make it public' },
      { to: '/connect/growth-track', label: 'Growth Track', note: 'Membership, gifts, and serving' }
    ]
  },
  {
    label: 'Ministries',
    items: [
      { to: '/ministries/get-involved', label: 'All Ministries', note: 'Every way to serve and belong' },
      { to: '/ministries/children', label: 'PVC Kids', note: 'Nursery to 5th grade' },
      { to: '/ministries/youth', label: 'The Hive', note: 'Middle & high school' },
      { to: '/ministries/small-groups', label: 'Small Groups', note: 'Fifty-plus groups' },
      { to: '/ministries/men', label: "Men's Ministry" },
      { to: '/ministries/women', label: 'Heart to Heart' },
      { to: '/ministries/missions', label: 'Global Missions' },
      { to: '/ministries/coffee-shop', label: 'Coffee Shop' }
    ]
  },
  { label: 'Sermons', to: '/sermons' },
  { label: 'Events', to: '/events' }
];
