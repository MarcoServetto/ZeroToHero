record Line(int number, String text){}

final Pattern newLineRegex= Pattern.compile("[\\x0B\\f\\r\\x85\\u2028\\u2029]");
final Pattern stringOrCommentRegex= Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"|//");
final String nonterminalStart= "[A-Z\\u0393\\u0394\\u0398\\u039B\\u039E\\u03A0\\u03A3\\u03A6\\u03A8\\u03A9\\u03B1-\\u03C9\\u2102\\u210D\\u2115\\u2119\\u211A\\u211D\\u2124]";
final String nonterminal= nonterminalStart + "[A-Za-z0-9]*";
final Pattern grammarLineRegex= Pattern.compile("(" + nonterminal + ") *::=.*");
final Pattern atomRegex= Pattern.compile("#[A-Za-z][A-Za-z0-9]*");
final Pattern atomsLineRegex= Pattern.compile(atomRegex + "(?:, " + atomRegex + ")* in (" + nonterminal + ")");
final Pattern wellFormednessLineRegex= Pattern.compile("in +(" + nonterminal + "):.*");
final Pattern keywordRegex= Pattern.compile(". (event|action|after|during|fact|if|error) .*");
final Pattern ifRegex= Pattern.compile(". if .+ return .+");
final Pattern propagateErrorRegex= Pattern.compile(". action propagate\\[(#[A-Za-z][A-Za-z0-9]*|" + nonterminalStart + "[A-Za-z0-9']*)\\] .+");
final Map<String, String> defined= new HashMap<>();
final Map<String, String> withAtoms= new HashMap<>();
final Map<String, String> atoms= new HashMap<>();
final Map<String, String> terms= new HashMap<>();
boolean failed= false;

void main(String[] args) throws IOException{
  if (args.length != 1 || !Files.isDirectory(Path.of(args[0]))){ System.err.println("usage: java DesignDocumentsParser.java folder; the files directly in folder are the documents of one DesignScope."); System.exit(1); }
  try (var files= Files.list(Path.of(args[0]))){
    for (var f: files.filter(Files::isRegularFile).sorted().toList()){ check(f); }
  }
  if (failed){ System.exit(1); }
}
void error(Path p, int line, String message){
  failed= true;
  System.err.println(p + ":" + line + ": " + message);
}
void check(Path p) throws IOException{
  String text;
  try{ text= Files.readString(p); }
  catch (CharacterCodingException e){ failed= true; System.err.println(p + ": the file is not UTF-8."); return; }
  var m= newLineRegex.matcher(text);
  if (m.find()){ error(p, lineOf(text, m.start()), "the character U+%04X represents a new line; lines end only with \"\\n\".".formatted((int)text.charAt(m.start()))); return; }
  if (!text.isEmpty() && !text.endsWith("\n")){ error(p, lineOf(text, text.length()), "the last line does not end with \"\\n\"."); return; }
  var sections= sections(p, lines(p, text.lines().toList()));
  for (int i= 0; i < sections.size(); i++){ section(p, sections, i); }
}
int lineOf(String text, int index){
  return (int)text.substring(0, index).chars().filter(c -> c == '\n').count() + 1;
}
int commentStart(String s){
  return stringOrCommentRegex.matcher(s).results().filter(r -> r.group().equals("//")).mapToInt(MatchResult::start).findFirst().orElse(-1);
}
List<Line> lines(Path p, List<String> raw){
  var joined= new ArrayList<Line>();
  Line open= null;
  for (int i= 0; i < raw.size(); i++){
    var l= open == null ? new Line(i + 1, raw.get(i)) : new Line(open.number(), open.text() + raw.get(i));
    open= raw.get(i).endsWith("\\") ? new Line(l.number(), l.text().substring(0, l.text().length() - 1)) : null;
    if (open == null){ joined.add(l); }
  }
  if (open != null){ error(p, raw.size(), "this line ends with a backslash, but no line follows to continue it."); joined.add(open); }
  var res= new ArrayList<Line>();
  for (var l: joined){
    int c= commentStart(l.text());
    var cut= c >= 0 ? l.text().substring(0, c) : l.text();
    if (c >= 0 && cut.matches(" *")){ continue; }
    if (cut.matches(".*\\\\ *")){ error(p, l.number(), "the last backslash of \"%s\" is followed by %s, not by the new line: a backslash escapes the new line only when the new line directly follows the backslash.".formatted(cut, c >= 0 ? "an end of line comment" : "spaces")); }
    res.add(new Line(l.number(), cut));
  }
  return res;
}
List<List<Line>> sections(Path p, List<Line> lines){
  var res= new ArrayList<List<Line>>();
  var current= new ArrayList<Line>();
  for (int i= 0; i < lines.size(); i++){
    var l= lines.get(i);
    if (!l.text().isEmpty()){ current.add(l); continue; }
    if (current.isEmpty() || i + 1 == lines.size()){ error(p, l.number(), "this empty line separates no two sections: two sections are separated by exactly one empty line, and a document neither starts nor ends with an empty line."); continue; }
    res.add(current);
    current= new ArrayList<>();
  }
  if (!current.isEmpty()){ res.add(current); }
  return res;
}
void section(Path p, List<List<Line>> sections, int i){
  var head= sections.get(i).getFirst();
  var rest= sections.get(i).subList(1, sections.get(i).size());
  boolean equality= head.text().startsWith("Notation[Equality]: ");
  boolean adds= head.text().matches("(Notation|Signature).*");
  if (!head.text().matches("Text: *")){ sections.get(i).forEach(l -> equalities(p, l, l == head ? adds : equality, l == head && adds && !equality)); }
  switch (head.text().replaceFirst(" *$", "")){
    case "Text:", "Invariant:" -> {}
    case String s when s.startsWith("Axiom: ") -> rest.forEach(l -> error(p, l.number(), "\"%s\" comes after the axiom line \"%s\": an Axiom section is one line \"Axiom: \" followed by any text; one empty line separates an Axiom section from the next section.".formatted(l.text(), head.text())));
    case "Implementation notes:" -> { if (i + 1 < sections.size()){ error(p, head.number(), "the \"Implementation notes:\" section is not the last section of its document."); } }
    case "Grammar:" -> rest.forEach(l -> grammarLine(p, l));
    case "Well formedness:" -> wellFormedness(p, head, rest, i == 0 ? List.of() : sections.get(i - 1));
    case "Story:" -> storyLines(p, rest);
    case "Accept Story:" -> acceptStory(p, sections, i, rest);
    case String s when s.matches("Aim Story \\(.+\\):") -> aimStory(p, sections, i, rest);
    case String s when s.matches("Define .*:") -> storyLines(p, rest);
    case String s when s.matches("Notation(\\[" + nonterminal + "\\])?: .*") -> notation(p, head, rest);
    case String s when s.startsWith("Terminology: ") -> terminology(p, head, rest);
    case String s when s.matches("Terminology .*:") -> storyLines(p, rest);
    case String s when s.startsWith("Signature: ") -> rest.forEach(l -> error(p, l.number(), "\"%s\" comes after the signature line \"%s\": a Signature section is one line \"Signature: \" followed by any text; one empty line separates a Signature section from the next section.".formatted(l.text(), head.text())));
    default -> error(p, head.number(), "\"%s\" is not a category line: the first line of a section is \"Text:\", \"Grammar:\", \"Well formedness:\", \"Story:\", \"Accept Story:\", \"Aim Story (\" followed by any text and \"):\", \"Define \" or \"Terminology \" followed by any text and \":\", \"Invariant:\" or \"Implementation notes:\", followed by any number of spaces, or \"Notation: \", \"Signature: \", \"Terminology: \" or \"Axiom: \" followed by any text.".formatted(head.text()));
  }
}
void equalities(Path p, Line l, boolean defined, boolean adds){
  var text= stringOrCommentRegex.matcher(l.text()).replaceAll("");
  if (text.chars().filter(c -> c == '\u225D').count() > (defined ? 1 : 0)){ error(p, l.number(), "\"%s\" has \"\u225D\" outside string literals: \"\u225D\" is written at most once in a line, and only in the first line of a Notation section or of a Signature section, or in a where line of a Notation[Equality] section.".formatted(l.text())); }
  if (adds && bareEquals(text)){ error(p, l.number(), "\"%s\" has \"=\" outside brackets and string literals: the first line of a Notation section or of a Signature section adds with \"\u225D\"; \"=\" is written in a condition, and in the first line of a Notation[Equality] section.".formatted(l.text())); }
}
boolean bareEquals(String text){
  int depth= 0;
  for (char c: text.toCharArray()){
    if ("([{".indexOf(c) >= 0){ depth++; }
    if (")]}".indexOf(c) >= 0){ depth--; }
    if (c == '=' && depth == 0){ return true; }
  }
  return false;
}
void terminology(Path p, Line head, List<Line> rest){
  var text= head.text().substring("Terminology: ".length());
  int colon= text.indexOf(": ");
  rest.forEach(l -> error(p, l.number(), "\"%s\" comes after the terminology line \"%s\": a Terminology section is one line \"Terminology: \", a term, \": \" and the meaning of the term; one empty line separates a Terminology section from the next section.".formatted(l.text(), head.text())));
  if (colon <= 0 || colon + 2 == text.length()){ error(p, head.number(), "\"%s\" has no term followed by \": \" and a meaning: a Terminology section is \"Terminology: \", a term, \": \" and the meaning of the term.".formatted(head.text())); return; }
  var term= text.substring(0, colon);
  var first= terms.putIfAbsent(term, p + ":" + head.number());
  if (first != null){ error(p, head.number(), "the term \"%s\" is defined again: %s defines it first.".formatted(term, first)); }
}
void grammarLine(Path p, Line l){
  var a= atomsLineRegex.matcher(l.text());
  if (a.matches()){ atomsLine(p, l, a.group(1)); return; }
  var m= grammarLineRegex.matcher(l.text());
  if (!m.matches()){ error(p, l.number(), "\"%s\" is not a grammar line: a grammar line is a Nonterminal (an uppercase letter from A to Z, one of the Greek capitals Gamma Delta Theta Lambda Xi Pi Sigma Phi Psi Omega, a lowercase Greek letter, or one of the double-struck letters C H N P Q R Z; then letters and digits), any number of spaces, \"::=\", then any text; or atoms (\"#\", a letter, then letters and digits) separated by \", \", then \" in \" and a Nonterminal.".formatted(l.text())); return; }
  var first= defined.putIfAbsent(m.group(1), p + ":" + l.number());
  if (first != null){ error(p, l.number(), "the Nonterminal %s is defined again: %s defines it first.".formatted(m.group(1), first)); }
  if (withAtoms.containsKey(m.group(1))){ error(p, l.number(), "the Nonterminal %s is defined with \"::=\", but %s gives atoms to it: only a Nonterminal with no \"::=\" has atoms.".formatted(m.group(1), withAtoms.get(m.group(1)))); }
}
void atomsLine(Path p, Line l, String nonterminal){
  withAtoms.putIfAbsent(nonterminal, p + ":" + l.number());
  if (defined.containsKey(nonterminal)){ error(p, l.number(), "\"%s\" gives atoms to %s, but %s defines it with \"::=\": only a Nonterminal with no \"::=\" has atoms.".formatted(l.text(), nonterminal, defined.get(nonterminal))); }
  for (var atom: atomRegex.matcher(l.text()).results().map(MatchResult::group).toList()){
    var first= atoms.putIfAbsent(atom, p + ":" + l.number());
    if (first != null){ error(p, l.number(), "the atom %s is named again: %s names it first.".formatted(atom, first)); }
  }
}
void wellFormedness(Path p, Line head, List<Line> rest, List<Line> before){
  boolean afterGrammar= !before.isEmpty() && before.getFirst().text().matches("Grammar: *");
  if (!afterGrammar){ error(p, head.number(), "this Well formedness section does not come directly after a Grammar section."); }
  var heads= before.stream().map(l -> grammarLineRegex.matcher(l.text())).filter(Matcher::matches).map(m -> m.group(1)).toList();
  for (var l: rest){
    var m= wellFormednessLineRegex.matcher(l.text());
    if (!m.matches()){ error(p, l.number(), "\"%s\" is not a well formedness line: a well formedness line is \"in\", one or more spaces, a Nonterminal (an uppercase letter from A to Z, one of the Greek capitals Gamma Delta Theta Lambda Xi Pi Sigma Phi Psi Omega, a lowercase Greek letter, or one of the double-struck letters C H N P Q R Z; then letters and digits), \":\", then any text.".formatted(l.text())); continue; }
    if (afterGrammar && !heads.contains(m.group(1))){ error(p, l.number(), "\"%s\" constrains %s, but the Grammar section directly before does not define %s.".formatted(l.text(), m.group(1), m.group(1))); }
  }
}
void notation(Path p, Line head, List<Line> rest){
  boolean where= head.text().endsWith(" where:");
  if (where && rest.isEmpty()){ error(p, head.number(), "\"%s\" ends with \" where:\", but no line \"- \" followed by any text comes after it.".formatted(head.text())); }
  for (var l: rest){
    if (where && l.text().startsWith("- ")){ continue; }
    error(p, l.number(), "\"%s\" comes after the notation line \"%s\": a Notation section is one line \"Notation: \" followed by any text, then, only when that line ends with \" where:\", one or more lines \"- \" followed by any text; one empty line separates two Notation sections.".formatted(l.text(), head.text()));
  }
}
String head(List<Line> section){ return section.getFirst().text().replaceFirst(" *$", ""); }
void aimStory(Path p, List<List<Line>> sections, int i, List<Line> rest){
  var rejected= (int)rest.stream().takeWhile(l -> l.text().matches("Rejected because .+: .+")).count();
  storyLines(p, rest.subList(rejected, rest.size()));
  if (i + 1 == sections.size() || !head(sections.get(i + 1)).equals("Accept Story:")){ error(p, sections.get(i).getFirst().number(), "the Aim Story \"%s\" is not directly followed by an Accept Story: an Aim Story is followed by one or more Accept Stories.".formatted(head(sections.get(i)))); }
}
void acceptStory(Path p, List<List<Line>> sections, int i, List<Line> rest){
  storyLines(p, rest);
  var before= i == 0 ? "" : head(sections.get(i - 1));
  if (!before.equals("Accept Story:") && !before.matches("Aim Story \\(.+\\):")){ error(p, sections.get(i).getFirst().number(), "this Accept Story comes directly after %s: an Accept Story comes directly after an Aim Story or after another Accept Story.".formatted(i == 0 ? "the start of the document" : "\"" + before + "\"")); }
}
void storyLines(Path p, List<Line> lines){
  for (int i= 0; i < lines.size(); i++){
    var l= lines.get(i);
    if (i == 26){ error(p, l.number(), "this is story line 27 of its section: the labels go only from A to Z."); return; }
    var label= (char)('A' + i) + " ";
    if (!l.text().startsWith(label)){ error(p, l.number(), "\"%s\" is story line %d of its section, so it starts with \"%s\": the labels of a section are A, B, C, ... in order, each followed by a space.".formatted(l.text(), i + 1, label)); return; }
    if (!keywordRegex.matcher(l.text()).matches()){ error(p, l.number(), "\"%s\" has no keyword after its label: after the label and a space, a story line has \"event\", \"action\", \"after\", \"during\", \"fact\", \"if\" or \"error\", then a space and any text; \"action\" can be followed by \" try\" or \" propagate\".".formatted(l.text())); continue; }
    if (l.text().startsWith(label + "if ") && !ifRegex.matcher(l.text()).matches()){ error(p, l.number(), "\"%s\" has the keyword \"if\", so after \"if\" it has a condition, then \" return \", then any text.".formatted(l.text())); }
    if (l.text().startsWith(label + "action propagate[") && !propagateErrorRegex.matcher(l.text()).matches()){ error(p, l.number(), "\"%s\" starts with \"action propagate[\", so it goes on with an Error (an atom or a metavariable), \"]\", a space and a condition.".formatted(l.text())); }
    if (l.text().matches(". (after|during) .*") && lines.subList(0, i).stream().noneMatch(e -> e.text().startsWith("action ", 2))){ error(p, l.number(), "\"%s\" has the keyword \"after\" or \"during\", so a line before it has the keyword \"action\", \"action try\" or \"action propagate\": an \"after\" line states a side effect of the last action before it, and a \"during\" line states how something external interacts with that action.".formatted(l.text())); }
    if (l.text().startsWith(label + "error ") && i + 1 < lines.size()){ error(p, l.number(), "\"%s\" has the keyword \"error\" and is not the last line of its section: an \"error\" line ends the call.".formatted(l.text())); }
  }
}
