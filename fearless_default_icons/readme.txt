Default icons for Fearless

Every icon is one SVG file.
The accepted icons are sorted by kind, one folder per kind:
- fearless_icons: the icon of Fearless (fearless.svg) and its companion (conflict.svg);
- applications: programs;
- devices: hardware and other physical things;
- files: data, documents and the places that hold them;
- actions: things a user does, such as save, undo or play;
- network: connections and communication;
- symbols: signs of state, such as ok, warning or lock;
- nature: weather, plants and animals;
- objects: everyday things, such as a key, a lantern or a compass;
- places: buildings and other places people make;
- transport: vehicles;
- science: the instruments and pictures of science and learning;
- food: things to eat;
- people: people of today and their work;
- sports: sports, their gear and their athletes;
- medieval: people of the Middle Ages, their ranks and their trades;
- creatures: creatures of myth and folklore, fantasy monsters, strange real animals and invented creatures;
- streets: road signs as different countries draw them, traffic lights and the other things of streets;
- games: games and the things of games.
A folder that grows past about 300 icons is split into narrower folders.
discarded_options holds designs worth keeping that are not accepted: other designs of the Fearless pair, and icons that an accepted icon replaced or outshone.
all_icons.png shows every accepted icon at 96 pixels, folder by folder.

The Fearless icon
The two bars of the F have the same length: they stand for object oriented and functional programming as peers.
The F leans forward on a tile that is blue on the left and orange on the right.
The conflict icon is the same tile cracked along its seam: it says "Fearless" together with unknown, broken link and unclear destination.

File format
Every icon is a 48x48 SVG file: width="48" height="48" viewBox="0 0 48 48".
An icon draws the same in any SVG program: it has no filters, no style sheets, no <text> and no external references.
An oval is a <path> arc, because some renderers draw an <ellipse> filled with a gradient as solid black.
The standard library is meant to ship these SVG files and to make a PNG file from an icon when a program needs one.

Making new icons
Two agents make an icon.
The first agent gets an inspiration and draws the icon.
The second agent does not get the inspiration: it looks at the drawing and makes it nicer with restraint.
It compares its version with the first one, and keeps the first one unless its own is clearly nicer.
A simple icon is a fine outcome; an agent asked to improve an icon tends to add detail that makes it worse.
Agents judge an icon by eye, not by a checklist.
An inspiration is a seed for variety.
A computer icon gets a detail level, a computer thing and a state.
A game icon gets a detail level, a game trope, a game kind, a look and a theme.
A subject icon gets a detail level, a subject and a mood.
A thing icon gets only its subject: the subject is the whole brief, with no mood or theme to colour it.
The subjects fill the gaps of the family: kinds of icon that are common in free icon sets and missing here.
A subject icon invites several uses: a lighthouse can stand for a notification centre, a guide or a game about ships.
The finished icon does not need to show its inspiration.
The idea of a weak icon can be drawn again from scratch: the new drawing is one more icon with a name of its own, and the weak icon stays.
inspirations.txt has one line for every icon an agent was ever asked to draw, so that an inspiration is given twice only to draw the idea of a weak icon again.
An icon does not reproduce the characters, logo or distinctive look of an existing game.

Tools
tools/Preview.java draws one icon at 256 pixels on white and on dark, and at 64, 48, 32 and 24 pixels.
tools/RenderSheet.java draws the icons listed in a text file, one path per line, as one sheet; an empty line leaves a gap.
Both run from this folder:
  java -ea -cp <jars> tools/Preview.java fearless_icons/fearless.svg preview.png
  java -ea -cp <jars> tools/RenderSheet.java list.txt sheet.png 96 14
<jars> is the class path of three jars of Coordinator/externalJars: skija-shared, the skija jar of the current platform, and types.
The last two arguments of RenderSheet are the cell size in pixels and the number of columns.
