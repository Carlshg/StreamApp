-- Fiktiver Katalog für die lokale Entwicklung.
INSERT INTO movies (id, release_year, data_as_of) VALUES
  ('blaue-stunde', 2022, '2026-11-24'),
  ('die-letzte-welle', 2024, '2026-11-24'),
  ('hinter-den-duenen', 2023, '2026-11-24'),
  ('lichtjahre', 2025, '2026-11-24'),
  ('nordgrat', 2021, '2026-11-24'),
  ('zwischen-den-baeumen', 2024, '2026-11-24');

INSERT INTO movie_texts (movie_id, lang, title, genre, description) VALUES
  ('blaue-stunde', 'de', 'Blaue Stunde', 'Drama', 'Als die letzte U-Bahn ausfällt, streifen eine Fotografin und ein Nachtbusfahrer bis zum Morgen durch die Stadt.'),
  ('blaue-stunde', 'en', 'Blue Hour', 'Drama', 'When the last subway is cancelled, a photographer and a night bus driver wander through the city until dawn.'),
  ('die-letzte-welle', 'de', 'Die letzte Welle', 'Drama', 'Vor dem Verkauf ihres Elternhauses kehrt Mara auf eine kleine Insel zurück. Die Tonbänder ihres Vaters führen sie noch einmal hinaus aufs Meer.'),
  ('die-letzte-welle', 'en', 'The Last Wave', 'Drama', 'Before selling her childhood home, Mara returns to a small island. Her father’s tapes take her back out to sea.'),
  ('hinter-den-duenen', 'de', 'Hinter den Dünen', 'Roadmovie', 'Zwei Schwestern fahren mit einem alten Lieferwagen durch die Wüste. Ihr einziger Wegweiser ist eine Postkarte ohne Absender.'),
  ('hinter-den-duenen', 'en', 'Beyond the Dunes', 'Road movie', 'Two sisters cross the desert in an old van, guided only by a postcard with no return address.'),
  ('lichtjahre', 'de', 'Lichtjahre', 'Science-Fiction', 'Eine Funktechnikerin empfängt am Rand des Sonnensystems eine Nachricht in ihrer eigenen Stimme. Die Antwort würde Jahre brauchen.'),
  ('lichtjahre', 'en', 'Light Years', 'Science fiction', 'At the edge of the solar system, a radio technician picks up a message in her own voice. A reply would take years.'),
  ('nordgrat', 'de', 'Nordgrat', 'Abenteuer', 'Kurz vor dem ersten Schnee bricht eine Bergführerin zum verlassenen Observatorium am Nordgrat auf. Dort brennt seit Tagen Licht.'),
  ('nordgrat', 'en', 'North Ridge', 'Adventure', 'Just before the first snowfall, a mountain guide heads for an abandoned observatory. A light has been on for days.'),
  ('zwischen-den-baeumen', 'de', 'Zwischen den Bäumen', 'Mystery', 'Ein Kartograf vermisst ein Waldstück, durch das bald eine Straße führen soll. Jeden Morgen liegt der markierte Pfad an einer anderen Stelle.'),
  ('zwischen-den-baeumen', 'en', 'Between the Trees', 'Mystery', 'A cartographer surveys a forest for a new road. Every morning the marked trail has moved.');

INSERT INTO offers (movie_id, country, provider, kind) VALUES
  ('blaue-stunde', 'DE', 'Netflix', 'subscription'),
  ('blaue-stunde', 'DE', 'Apple TV', 'rent'),
  ('blaue-stunde', 'AT', 'Prime Video', 'subscription'),
  ('blaue-stunde', 'US', 'Apple TV', 'buy'),
  ('die-letzte-welle', 'DE', 'Prime Video', 'subscription'),
  ('die-letzte-welle', 'AT', 'Apple TV', 'rent'),
  ('die-letzte-welle', 'US', 'Prime Video', 'rent'),
  ('hinter-den-duenen', 'DE', 'Apple TV', 'buy'),
  ('hinter-den-duenen', 'US', 'Prime Video', 'subscription'),
  ('lichtjahre', 'DE', 'Disney+', 'subscription'),
  ('lichtjahre', 'DE', 'Apple TV', 'buy'),
  ('lichtjahre', 'AT', 'Disney+', 'subscription'),
  ('lichtjahre', 'US', 'Disney+', 'subscription'),
  ('nordgrat', 'DE', 'Prime Video', 'rent'),
  ('nordgrat', 'AT', 'Netflix', 'subscription'),
  ('nordgrat', 'US', 'Apple TV', 'rent'),
  ('zwischen-den-baeumen', 'DE', 'Netflix', 'subscription'),
  ('zwischen-den-baeumen', 'AT', 'Apple TV', 'buy');
