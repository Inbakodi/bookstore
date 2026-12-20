-- V2: catalogue seed data (generated from the frontend mockData.js).
-- Books are inserted in order so identity ids 1..24 correspond to mock ids b1..b24.

INSERT INTO categories (id, name, icon, description, sort_order) VALUES
  ('fiction', 'Fiction', 'bi-book', 'Novels and stories that transport you.', 1),
  ('mystery', 'Mystery & Thriller', 'bi-search', 'Page-turning suspense and whodunits.', 2),
  ('scifi', 'Sci-Fi & Fantasy', 'bi-rocket-takeoff', 'Other worlds, futures and magic.', 3),
  ('nonfiction', 'Non-Fiction', 'bi-lightbulb', 'Ideas, history and true stories.', 4),
  ('business', 'Business & Tech', 'bi-graph-up-arrow', 'Lead, build and learn.', 5),
  ('children', 'Children''s', 'bi-stars', 'Picture books to young readers.', 6);

INSERT INTO brands (name) VALUES
  ('Harbor Press'),
  ('Northlight Books'),
  ('Meridian House'),
  ('Quill & Co'),
  ('Bluebird Publishing');

INSERT INTO books (title, author, category_id, brand_id, price, rating, review_count, cover_from, cover_to, pages, published_year, description, stock, bestseller, is_new) VALUES
  ('The Lantern Keeper', 'Maren Ellis', 'fiction', (SELECT id FROM brands WHERE name = 'Harbor Press'), 16.99, 4.6, 812, '#1f3a5f', '#4f7cac', 342, 2022, 'A lighthouse keeper’s daughter uncovers a century of family secrets hidden along a fog-bound coast.', 25, true, false),
  ('Salt and Honey', 'Priya Raman', 'fiction', (SELECT id FROM brands WHERE name = 'Quill & Co'), 14.50, 4.3, 421, '#8a4b08', '#e0a458', 288, 2021, 'A tender multigenerational story about food, migration and the recipes we carry with us.', 25, false, false),
  ('A Quiet Orchard', 'Tom Hallett', 'fiction', (SELECT id FROM brands WHERE name = 'Meridian House'), 13.99, 4.1, 197, '#386641', '#a7c957', 256, 2020, 'Two estranged brothers return to the family farm for one last harvest.', 25, false, false),
  ('Letters from Lisbon', 'Ana Duarte', 'fiction', (SELECT id FROM brands WHERE name = 'Northlight Books'), 17.50, 4.5, 530, '#6d2e46', '#d98ca6', 310, 2023, 'A love story told through letters across decades and continents.', 25, false, true),
  ('The Midnight Ledger', 'Callum Reeve', 'mystery', (SELECT id FROM brands WHERE name = 'Harbor Press'), 15.99, 4.7, 1204, '#111827', '#6b7280', 364, 2023, 'An accountant finds a second set of books and a trail leading to a city-wide conspiracy.', 25, true, false),
  ('Dead Air', 'Jo Whitaker', 'mystery', (SELECT id FROM brands WHERE name = 'Bluebird Publishing'), 12.99, 4.2, 676, '#7f1d1d', '#ef4444', 301, 2021, 'A late-night radio host receives calls from someone who knows too much.', 25, false, false),
  ('The Glass Archivist', 'Elena Voss', 'mystery', (SELECT id FROM brands WHERE name = 'Meridian House'), 16.50, 4.4, 349, '#0f4c5c', '#5fa8b8', 328, 2022, 'In a museum after dark, a missing artifact points to an insider.', 25, false, false),
  ('Cold Harbor', 'Declan Frye', 'mystery', (SELECT id FROM brands WHERE name = 'Northlight Books'), 14.99, 4.0, 288, '#2b2d42', '#8d99ae', 295, 2019, 'A detective returns to her hometown to solve a decades-old disappearance.', 25, false, false),
  ('Starfall Protocol', 'Imani Okoye', 'scifi', (SELECT id FROM brands WHERE name = 'Northlight Books'), 18.99, 4.8, 1530, '#240046', '#7b2cbf', 412, 2023, 'First contact goes wrong when the signal turns out to be a warning.', 25, true, false),
  ('The Ember Crown', 'Rhea Calloway', 'scifi', (SELECT id FROM brands WHERE name = 'Bluebird Publishing'), 17.99, 4.5, 902, '#7c2d12', '#fb923c', 480, 2022, 'A reluctant heir must win back a kingdom with a dragon she cannot control.', 25, false, false),
  ('Orbit of Glass', 'Kenji Mori', 'scifi', (SELECT id FROM brands WHERE name = 'Harbor Press'), 15.50, 4.2, 355, '#0b132b', '#3a86ff', 356, 2021, 'A station engineer notices the habitat is slowly drifting off course.', 25, false, false),
  ('Mapmakers of Vael', 'S. J. Archer', 'scifi', (SELECT id FROM brands WHERE name = 'Quill & Co'), 16.00, 4.3, 468, '#1b4332', '#74c69d', 440, 2020, 'An apprentice cartographer discovers maps that rewrite the land they chart.', 25, false, true),
  ('The Long Now', 'Dr. Helen Brandt', 'nonfiction', (SELECT id FROM brands WHERE name = 'Meridian House'), 21.99, 4.6, 740, '#3d405b', '#f2cc8f', 384, 2022, 'How deep-time thinking can change the way we plan our lives and societies.', 25, false, false),
  ('Salt Roads', 'Marcus Ndlovu', 'nonfiction', (SELECT id FROM brands WHERE name = 'Quill & Co'), 19.50, 4.4, 311, '#6a040f', '#faa307', 352, 2021, 'A global history of trade routes told through one humble commodity.', 25, false, false),
  ('Mindful Mornings', 'Aisha Kapoor', 'nonfiction', (SELECT id FROM brands WHERE name = 'Bluebird Publishing'), 14.00, 4.0, 520, '#355070', '#e56b6f', 224, 2020, 'Small daily practices for calmer, more focused days.', 25, false, false),
  ('Unseen Rivers', 'Lars Eklund', 'nonfiction', (SELECT id FROM brands WHERE name = 'Northlight Books'), 20.50, 4.5, 263, '#003049', '#669bbc', 336, 2023, 'A naturalist follows the hidden waterways beneath our cities.', 25, false, true),
  ('Build Once, Scale Twice', 'Nadia Petrova', 'business', (SELECT id FROM brands WHERE name = 'Harbor Press'), 24.99, 4.5, 689, '#0d1b2a', '#1b9aaa', 296, 2023, 'Pragmatic lessons for founders scaling products and teams.', 25, true, false),
  ('Clean Interfaces', 'Owen Marsh', 'business', (SELECT id FROM brands WHERE name = 'Quill & Co'), 29.99, 4.7, 934, '#264653', '#2a9d8f', 318, 2022, 'A practical guide to designing and building maintainable front-end applications.', 25, false, false),
  ('The Data Storyteller', 'Grace Lindqvist', 'business', (SELECT id FROM brands WHERE name = 'Meridian House'), 26.50, 4.3, 402, '#14213d', '#fca311', 270, 2021, 'Turn spreadsheets into persuasive narratives that drive decisions.', 25, false, false),
  ('Lead Without Titles', 'Samuel Adeyemi', 'business', (SELECT id FROM brands WHERE name = 'Bluebird Publishing'), 18.00, 4.1, 275, '#4a4e69', '#c9ada7', 240, 2019, 'Influence, ownership and leadership from wherever you sit.', 25, false, false),
  ('Pip and the Paper Moon', 'Lucy Fenwick', 'children', (SELECT id FROM brands WHERE name = 'Bluebird Publishing'), 9.99, 4.9, 1120, '#023e8a', '#ffd166', 40, 2022, 'A gentle bedtime story about a small fox who wants to catch the moon.', 25, true, false),
  ('The Great Bug Parade', 'Oli Brandt', 'children', (SELECT id FROM brands WHERE name = 'Harbor Press'), 8.99, 4.4, 390, '#2d6a4f', '#ffba08', 36, 2021, 'A rhyming, counting adventure through the garden.', 25, false, false),
  ('Zara Builds a Robot', 'Maya Chen', 'children', (SELECT id FROM brands WHERE name = 'Northlight Books'), 10.99, 4.6, 520, '#9d0208', '#48cae4', 48, 2023, 'Zara and her cardboard robot learn that mistakes are how inventions begin.', 25, false, true),
  ('Where the Tides Sleep', 'Hana Sato', 'children', (SELECT id FROM brands WHERE name = 'Quill & Co'), 11.50, 4.5, 244, '#0077b6', '#caf0f8', 44, 2020, 'A lyrical picture book about the creatures who live at the edge of the sea.', 25, false, false);
