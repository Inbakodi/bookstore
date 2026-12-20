export const categories = [
  { id: 'fiction', name: 'Fiction', icon: 'bi-book', description: 'Novels and stories that transport you.' },
  { id: 'mystery', name: 'Mystery & Thriller', icon: 'bi-search', description: 'Page-turning suspense and whodunits.' },
  { id: 'scifi', name: 'Sci-Fi & Fantasy', icon: 'bi-rocket-takeoff', description: 'Other worlds, futures and magic.' },
  { id: 'nonfiction', name: 'Non-Fiction', icon: 'bi-lightbulb', description: 'Ideas, history and true stories.' },
  { id: 'business', name: 'Business & Tech', icon: 'bi-graph-up-arrow', description: 'Lead, build and learn.' },
  { id: 'children', name: "Children's", icon: 'bi-stars', description: 'Picture books to young readers.' },
];

// "brand" = publisher
export const brands = [
  'Harbor Press',
  'Northlight Books',
  'Meridian House',
  'Quill & Co',
  'Bluebird Publishing',
];

// `cover` is a CSS color pair used by <BookCover /> so the mock data needs no image assets.
const b = (id, title, author, category, brand, price, rating, reviews, cover, pages, year, description, extra = {}) => ({
  id,
  title,
  author,
  category,
  brand,
  price,
  rating,
  reviews,
  cover,
  pages,
  year,
  description,
  stock: 25,
  ...extra,
});

export const books = [
  b('b1', 'The Lantern Keeper', 'Maren Ellis', 'fiction', 'Harbor Press', 16.99, 4.6, 812, ['#1f3a5f', '#4f7cac'], 342, 2022,
    'A lighthouse keeper’s daughter uncovers a century of family secrets hidden along a fog-bound coast.', { bestseller: true }),
  b('b2', 'Salt and Honey', 'Priya Raman', 'fiction', 'Quill & Co', 14.5, 4.3, 421, ['#8a4b08', '#e0a458'], 288, 2021,
    'A tender multigenerational story about food, migration and the recipes we carry with us.'),
  b('b3', 'A Quiet Orchard', 'Tom Hallett', 'fiction', 'Meridian House', 13.99, 4.1, 197, ['#386641', '#a7c957'], 256, 2020,
    'Two estranged brothers return to the family farm for one last harvest.'),
  b('b4', 'Letters from Lisbon', 'Ana Duarte', 'fiction', 'Northlight Books', 17.5, 4.5, 530, ['#6d2e46', '#d98ca6'], 310, 2023,
    'A love story told through letters across decades and continents.', { isNew: true }),
  b('b5', 'The Midnight Ledger', 'Callum Reeve', 'mystery', 'Harbor Press', 15.99, 4.7, 1204, ['#111827', '#6b7280'], 364, 2023,
    'An accountant finds a second set of books and a trail leading to a city-wide conspiracy.', { bestseller: true }),
  b('b6', 'Dead Air', 'Jo Whitaker', 'mystery', 'Bluebird Publishing', 12.99, 4.2, 676, ['#7f1d1d', '#ef4444'], 301, 2021,
    'A late-night radio host receives calls from someone who knows too much.'),
  b('b7', 'The Glass Archivist', 'Elena Voss', 'mystery', 'Meridian House', 16.5, 4.4, 349, ['#0f4c5c', '#5fa8b8'], 328, 2022,
    'In a museum after dark, a missing artifact points to an insider.'),
  b('b8', 'Cold Harbor', 'Declan Frye', 'mystery', 'Northlight Books', 14.99, 4.0, 288, ['#2b2d42', '#8d99ae'], 295, 2019,
    'A detective returns to her hometown to solve a decades-old disappearance.'),
  b('b9', 'Starfall Protocol', 'Imani Okoye', 'scifi', 'Northlight Books', 18.99, 4.8, 1530, ['#240046', '#7b2cbf'], 412, 2023,
    'First contact goes wrong when the signal turns out to be a warning.', { bestseller: true }),
  b('b10', 'The Ember Crown', 'Rhea Calloway', 'scifi', 'Bluebird Publishing', 17.99, 4.5, 902, ['#7c2d12', '#fb923c'], 480, 2022,
    'A reluctant heir must win back a kingdom with a dragon she cannot control.'),
  b('b11', 'Orbit of Glass', 'Kenji Mori', 'scifi', 'Harbor Press', 15.5, 4.2, 355, ['#0b132b', '#3a86ff'], 356, 2021,
    'A station engineer notices the habitat is slowly drifting off course.'),
  b('b12', 'Mapmakers of Vael', 'S. J. Archer', 'scifi', 'Quill & Co', 16.0, 4.3, 468, ['#1b4332', '#74c69d'], 440, 2020,
    'An apprentice cartographer discovers maps that rewrite the land they chart.', { isNew: true }),
  b('b13', 'The Long Now', 'Dr. Helen Brandt', 'nonfiction', 'Meridian House', 21.99, 4.6, 740, ['#3d405b', '#f2cc8f'], 384, 2022,
    'How deep-time thinking can change the way we plan our lives and societies.'),
  b('b14', 'Salt Roads', 'Marcus Ndlovu', 'nonfiction', 'Quill & Co', 19.5, 4.4, 311, ['#6a040f', '#faa307'], 352, 2021,
    'A global history of trade routes told through one humble commodity.'),
  b('b15', 'Mindful Mornings', 'Aisha Kapoor', 'nonfiction', 'Bluebird Publishing', 14.0, 4.0, 520, ['#355070', '#e56b6f'], 224, 2020,
    'Small daily practices for calmer, more focused days.'),
  b('b16', 'Unseen Rivers', 'Lars Eklund', 'nonfiction', 'Northlight Books', 20.5, 4.5, 263, ['#003049', '#669bbc'], 336, 2023,
    'A naturalist follows the hidden waterways beneath our cities.', { isNew: true }),
  b('b17', 'Build Once, Scale Twice', 'Nadia Petrova', 'business', 'Harbor Press', 24.99, 4.5, 689, ['#0d1b2a', '#1b9aaa'], 296, 2023,
    'Pragmatic lessons for founders scaling products and teams.', { bestseller: true }),
  b('b18', 'Clean Interfaces', 'Owen Marsh', 'business', 'Quill & Co', 29.99, 4.7, 934, ['#264653', '#2a9d8f'], 318, 2022,
    'A practical guide to designing and building maintainable front-end applications.'),
  b('b19', 'The Data Storyteller', 'Grace Lindqvist', 'business', 'Meridian House', 26.5, 4.3, 402, ['#14213d', '#fca311'], 270, 2021,
    'Turn spreadsheets into persuasive narratives that drive decisions.'),
  b('b20', 'Lead Without Titles', 'Samuel Adeyemi', 'business', 'Bluebird Publishing', 18.0, 4.1, 275, ['#4a4e69', '#c9ada7'], 240, 2019,
    'Influence, ownership and leadership from wherever you sit.'),
  b('b21', 'Pip and the Paper Moon', 'Lucy Fenwick', 'children', 'Bluebird Publishing', 9.99, 4.9, 1120, ['#023e8a', '#ffd166'], 40, 2022,
    'A gentle bedtime story about a small fox who wants to catch the moon.', { bestseller: true }),
  b('b22', 'The Great Bug Parade', 'Oli Brandt', 'children', 'Harbor Press', 8.99, 4.4, 390, ['#2d6a4f', '#ffba08'], 36, 2021,
    'A rhyming, counting adventure through the garden.'),
  b('b23', 'Zara Builds a Robot', 'Maya Chen', 'children', 'Northlight Books', 10.99, 4.6, 520, ['#9d0208', '#48cae4'], 48, 2023,
    'Zara and her cardboard robot learn that mistakes are how inventions begin.', { isNew: true }),
  b('b24', 'Where the Tides Sleep', 'Hana Sato', 'children', 'Quill & Co', 11.5, 4.5, 244, ['#0077b6', '#caf0f8'], 44, 2020,
    'A lyrical picture book about the creatures who live at the edge of the sea.'),
];

export const demoUser = {
  id: 'u1',
  name: 'Alex Morgan',
  email: 'alex@example.com',
  password: 'password123', // mock only — real auth must be handled server-side
  giftPoints: 1250,
  addresses: [
    { id: 'a1', label: 'Home', fullName: 'Alex Morgan', line1: '42 Willow Lane', city: 'Portland', state: 'OR', postalCode: '97201', country: 'USA', phone: '555-0134' },
    { id: 'a2', label: 'Work', fullName: 'Alex Morgan', line1: '800 Market Street, Suite 12', city: 'Portland', state: 'OR', postalCode: '97204', country: 'USA', phone: '555-0178' },
  ],
};

const hoursAgo = (h) => new Date(Date.now() - h * 3600 * 1000).toISOString();

// Dates are relative to "now" so the 48-hour cancellation rule can be demonstrated on every run.
export const seedOrders = [
  {
    id: 'BK-100231',
    userId: 'u1',
    placedAt: hoursAgo(6),
    status: 'Processing',
    items: [
      { bookId: 'b9', title: 'Starfall Protocol', price: 18.99, quantity: 1 },
      { bookId: 'b21', title: 'Pip and the Paper Moon', price: 9.99, quantity: 2 },
    ],
    subtotal: 38.97, shipping: 0, pointsUsed: 0, pointsDiscount: 0, total: 38.97,
    address: demoUser.addresses[0],
    payment: { method: 'credit', brand: 'Visa', last4: '4242' },
  },
  {
    id: 'BK-100198',
    userId: 'u1',
    placedAt: hoursAgo(72),
    status: 'Shipped',
    items: [{ bookId: 'b5', title: 'The Midnight Ledger', price: 15.99, quantity: 1 }],
    subtotal: 15.99, shipping: 4.99, pointsUsed: 0, pointsDiscount: 0, total: 20.98,
    address: demoUser.addresses[1],
    payment: { method: 'debit', brand: 'Mastercard', last4: '4444' },
  },
  {
    id: 'BK-100077',
    userId: 'u1',
    placedAt: hoursAgo(24 * 40),
    status: 'Delivered',
    items: [
      { bookId: 'b18', title: 'Clean Interfaces', price: 29.99, quantity: 1 },
      { bookId: 'b17', title: 'Build Once, Scale Twice', price: 24.99, quantity: 1 },
    ],
    subtotal: 54.98, shipping: 0, pointsUsed: 500, pointsDiscount: 5, total: 49.98,
    address: demoUser.addresses[0],
    payment: { method: 'credit', brand: 'Visa', last4: '4242' },
  },
  {
    id: 'BK-099950',
    userId: 'u1',
    placedAt: hoursAgo(24 * 90),
    status: 'Delivered',
    items: [
      { bookId: 'b1', title: 'The Lantern Keeper', price: 16.99, quantity: 1 },
      { bookId: 'b11', title: 'Orbit of Glass', price: 15.5, quantity: 1 },
    ],
    subtotal: 32.49, shipping: 4.99, pointsUsed: 0, pointsDiscount: 0, total: 37.48,
    address: demoUser.addresses[0],
    payment: { method: 'credit', brand: 'Visa', last4: '4242' },
  },
];
