Default icons for Fearless

Every icon is one SVG file.
fearless.svg is the icon of Fearless and conflict.svg is its companion: these two are in no folder.
Every other accepted icon is in one of 16 folders, chosen by what the picture shows.
Ask in this order; the first folder that fits holds the icon:
- fearless: another design for the icon of Fearless or for its conflict icon, whatever is drawn on it;
- sign: the plate of a road sign, whatever is drawn on it;
- game: a scene of a computer game, or gear for playing at a table or on a screen, such as dice, cards or a gamepad; toys are in object;
- sport: a sport: people doing it, its gear, its prizes;
- fantasy: beings and magic things that exist only in tales;
- document: a file, a folder, or paper with writing or drawings on it; the commands copy, paste and edit are in symbol;
- symbol: a picture with a meaning in programs: a command, a state, a user, a window, an arrow, an abstract mark such as a heart or a star.
  These things are always in symbol: magnifying glass, floppy disk, scissors, paper clip, funnel, push pin, paper plane, gear wheel, envelope, inbox tray, globe, chain, plain cloud, bell, bookmark, padlock, house, trash can, burning wall, shield;
- person: a human of any trade and any century;
- animal: a real animal, living or extinct;
- food: what people eat or drink;
- nature: what people do not make: plants, weather, sky, fire, water, stones, atoms;
- vehicle: what carries people or goods;
- street: what stands or lies along a road, except the road signs: traffic lights, mailboxes, lamps, benches, barriers;
- place: a building or another large built thing;
- device: electronics for data, sound, pictures or signals, with their parts and cables, and robots; a lamp, a drill or a refrigerator is in object;
- object: everything else made by people.
discarded_options holds designs worth keeping that are not accepted: other designs of the Fearless pair, and icons that an accepted icon replaced or outshone.
all_icons.png shows every accepted icon at 96 pixels, folder by folder.

Names
The standard library is meant to autoload the icons from a folder named icons: animal/kiwi_sleeping.svg is the type base.IconsAnimalKiwiSleeping.
The name is the only text about an icon, so the name says what a person would type to find the picture.
- Name what is drawn, with the most common American word. In symbol, name the meaning: save, not floppy_disk.
- The main word comes first and the detail follows: umbrella_snowy. A fixed English name stays whole: hot_air_balloon.
- The best and plainest picture of a thing has the bare word: anchor. Every other picture of that thing adds one difference that a person sees and that the other pictures do not have: a pose, a second thing, a color.
- A trade is followed by the tool or the clothes: archer_hood. A sport is followed by what is seen: gymnastics_rings.
- A sign or a street thing drawn as one country draws it ends with the country: moose_sweden.
- A game scene is the kind of game, then its world: pinball_vampire.
- In fearless, the conflict icon of lion is lion_conflict; one more conflict icon of the same design adds one difference: tower_conflict_cracked.
- A name does not repeat its folder, and has no number, no trademark, no name of an existing game and no name of a real person.
- Every word is made of lowercase letters and digits and starts with a letter; words are joined by one underscore.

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
A fearless icon gets only an idea for the icon of Fearless; its conflict icon shows the same design in trouble, and the blue part and the orange part share the trouble equally.
The subjects fill the gaps of the family: kinds of icon that are common in free icon sets and missing here.
A subject icon invites several uses: a lighthouse can stand for a notification centre, a guide or a game about ships.
The finished icon does not need to show its inspiration.
The idea of a weak icon can be drawn again from scratch: the new drawing is one more icon with a name of its own, and the weak icon stays.
inspirations.txt has one line for every icon an agent was ever asked to draw, starting with the path of the icon, so that an inspiration is given twice only to draw the idea of a weak icon again.
An icon does not reproduce the characters, logo or distinctive look of an existing game.

Tools
tools/Preview.java draws one icon at 256 pixels on white and on dark, and at 64, 48, 32 and 24 pixels.
tools/RenderSheet.java draws the icons listed in a text file, one path per line, as one sheet; an empty line leaves a gap.
Both run from this folder:
  java -ea -cp <jars> tools/Preview.java fearless.svg preview.png
  java -ea -cp <jars> tools/RenderSheet.java list.txt sheet.png 96 14
<jars> is the class path of three jars of Coordinator/externalJars: skija-shared, the skija jar of the current platform, and types.
The last two arguments of RenderSheet are the cell size in pixels and the number of columns.
