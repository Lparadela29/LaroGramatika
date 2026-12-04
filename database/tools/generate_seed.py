"""
Generates database/seed.sql from the content defined below.

Usage (from the project root):
    python database/tools/generate_seed.py

To add items, append to the lists in LEVEL_ITEMS and run the script again.
All Filipino content should be reviewed by the partner Filipino teacher.
"""
import json
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "seed.sql"


def q(value):
    """SQL-quote a Python value."""
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "TRUE" if value else "FALSE"
    if isinstance(value, (int, float)):
        return str(value)
    if isinstance(value, (dict, list)):
        value = json.dumps(value, ensure_ascii=False)
        return "'" + value.replace("'", "''") + "'::jsonb"
    return "'" + str(value).replace("'", "''") + "'"


# ---------------------------------------------------------------- settings
SETTINGS = [
    ("mastery.threshold", "70", "Minimum first-attempt accuracy (%) to clear a level"),
    ("stars.two", "85", "First-attempt accuracy (%) for 2 or 3 stars"),
    ("lives.start", "3", "Starting lives in maze levels"),
    ("lives.max", "5", "Maximum lives in maze levels"),
    ("chaser.stepMs", "650", "Milliseconds per tile for chasers (higher = slower)"),
    ("scaffold.attempt", "3", "Wrong attempt number that triggers the scaffold"),
    ("reveal.attempt", "5", "Wrong attempt number that reveals the answer"),
    ("hints.max", "2", "Maximum hints per item"),
    ("login.maxAttempts", "5", "Failed sign-ins before lock"),
    ("login.lockMinutes", "5", "Lock duration in minutes"),
    ("reset.validMinutes", "30", "Password reset link validity in minutes"),
    ("verify.validHours", "24", "Email verification link validity in hours"),
]

# ---------------------------------------------------------------- error codes
# {choice} and {label} are replaced with the learner's chosen piece and its label.
ERROR_CODES = [
    ("BAHAGI_SWAP", "MAZE_BAHAGI",
     "Ang '{choice}' ay {label}. Tandaan: ang SIMUNO ang pinag-uusapan, at ang PANAGURI ang nagsasabi tungkol dito.", False),
    ("BAHAGI_INCOMPLETE", "MAZE_BAHAGI",
     "Ang '{choice}' ay bahagi lang. Piliin ang buong bahaging hinihingi.", False),
    ("GENERAL_MAZE_BAHAGI", "MAZE_BAHAGI",
     "Ang simuno ang pinag-uusapan sa pangungusap. Ang panaguri ang nagsasabi tungkol sa simuno.", True),
    ("SUGNAY_INCLUDES_PANGATNIG", "MAZE_SUGNAY",
     "May kasamang pangatnig ang napili mo. Ang malayang sugnay ay walang 'at,' 'pero,' 'o,' o 'kaya.'", False),
    ("SUGNAY_INCOMPLETE", "MAZE_SUGNAY",
     "Hindi buo ang diwa ng '{choice}.' Kailangan ng sugnay ang simuno at panaguri.", False),
    ("GENERAL_MAZE_SUGNAY", "MAZE_SUGNAY",
     "Ang malayang sugnay ay may simuno at panaguri, at kaya nitong tumayo nang mag-isa.", True),
    ("TAMBALAN_NOT_PANGATNIG", "MAZE_TAMBALAN",
     "Ang '{choice}' ay hindi pangatnig. Hanapin ang salitang nagdudugtong sa dalawang sugnay, tulad ng at, pero, o, at kaya.", False),
    ("TAMBALAN_IS_PAYAK", "MAZE_TAMBALAN",
     "Isa lang ang sugnay sa pangungusap na iyan. Hanapin ang may dalawang sugnay na pinagdugtong ng pangatnig.", False),
    ("GENERAL_MAZE_TAMBALAN", "MAZE_TAMBALAN",
     "Ang tambalang pangungusap ay may dalawang malayang sugnay na pinagdugtong ng pangatnig.", True),
    ("PANANDA_WRONG_TYPE", "MAZE_PANANDA",
     "Ang '{choice}' ay pananda ng {label}. Tingnan kung naglilista, nagsusunod-sunod, o nagpapaliwanag ang teksto.", False),
    ("PANANDA_WRONG_ORDER", "MAZE_PANANDA",
     "Ang '{choice}' ay para sa ibang bahagi ng pagkakasunod-sunod. Tingnan kung ano ang nauna at ang sumunod.", False),
    ("GENERAL_MAZE_PANANDA", "MAZE_PANANDA",
     "Basahin muli ang teksto. Piliin ang panandang bagay sa paglilista, pagkakasunod-sunod, o pagpapaliwanag.", True),
    ("TAMBALAN_WRONG_RELATION", "BUILD_TAMBALAN",
     "Hindi angkop ang pangatnig. Ang 'at' ay pagdaragdag, ang 'pero' ay pagsalungat, ang 'o' ay pagpili, at ang 'kaya' ay bunga.", False),
    ("TAMBALAN_UNRELATED", "BUILD_TAMBALAN",
     "Hindi magkaugnay ang dalawang sugnay na ito. Pumili ng sugnay na tungkol sa parehong pangyayari.", False),
    ("TAMBALAN_ORDER", "BUILD_TAMBALAN",
     "Baliktad ang ayos. Sa 'kaya,' nauuna ang dahilan bago ang bunga.", False),
    ("GENERAL_BUILD_TAMBALAN", "BUILD_TAMBALAN",
     "Pagdugtungin ang dalawang magkaugnay na sugnay gamit ang angkop na pangatnig.", True),
    ("TALATA_OFF_TOPIC", "BUILD_TALATA",
     "Hindi bahagi ng kuwento ang isang pangungusap na ginamit mo.", False),
    ("TALATA_MARKER_POSITION", "BUILD_TALATA",
     "Wala sa tamang puwesto ang isang pananda. Ang 'Una' ay para sa simula, at ang 'Sa wakas' ay para sa huling pangyayari.", False),
    ("TALATA_ORDER", "BUILD_TALATA",
     "Hindi tama ang pagkakasunod-sunod ng mga pangyayari.", False),
    ("GENERAL_BUILD_TALATA", "BUILD_TALATA",
     "Ayusin ang mga pangyayari mula sa una hanggang sa huli, at gamitin ang angkop na pananda.", True),
    ("SUGNAY_BAHAGI_SWAP", "BUILD_SUGNAY",
     "Ang '{choice}' ay {label}. Sa bawat sugnay, ilagay ang PANAGURI sa unang kahon at ang SIMUNO sa ikalawang kahon.", False),
    ("SUGNAY_WRONG_PAIR", "BUILD_SUGNAY",
     "Basahin ang bawat sugnay. Bagay ba ang simuno sa panaguri? Itanong: sino o ano ang gumawa nito?", False),
    ("GENERAL_BUILD_SUGNAY", "BUILD_SUGNAY",
     "Ang bawat sugnay ay may PANAGURI at SIMUNO. Ilagay ang tamang bahagi sa bawat kahon.", True),
]

# ---------------------------------------------------------------- islands and levels
ISLANDS = [
    (1, 1, "Isla ng Bahagi", "Unang Markahan"),
    (2, 2, "Isla ng Sugnay", "Ikalawang Markahan"),
    (3, 3, "Isla ng Pananda", "Ikatlong Markahan"),
    (4, 4, "Isla ng Tambalan", "Ikaapat na Markahan"),
]

# id, island, order, title, activity, competency, items_per_session, intro (| separates screens),
# worked example (one object, or a list for several example screens)
# Hidden levels stay in the table (inactive, order_no moved past 100) so past sessions and attempts keep
# pointing to real rows. Levels 4 and 6 were removed from Isla ng Pananda: they repeated level 2.
INACTIVE_LEVELS = {4, 6}
LEVELS = [
    (1, 1, 1, "Hanapin ang Bahagi", "MAZE_BAHAGI", "Pagtukoy sa simuno at panaguri", 10,
     "Ang SIMUNO ang pinag-uusapan sa pangungusap.|Ang PANAGURI ang nagsasabi tungkol sa simuno.",
     [{"sentence": "Ang mga bata ay naglalaro sa parke.", "highlight": "Ang mga bata", "label": "SIMUNO",
       "explain": "Sila ang pinag-uusapan sa pangungusap."},
      {"sentence": "Ang mga bata ay naglalaro sa parke.", "highlight": "ay naglalaro sa parke", "label": "PANAGURI",
       "explain": "Ito ang nagsasabi kung ano ang ginagawa ng mga bata."}]),
    (2, 3, 1, "Detektib ng Pananda I", "MAZE_PANANDA", "Pananda sa paglilista/paglalarawan at pagkakasunod-sunod", 10,
     "May mga salitang tumutulong sa atin na sundan ang teksto.|Ang 'Una,' 'Pagkatapos,' at 'Sa wakas' ay nagsasabi ng pagkakasunod-sunod.",
     {"sentence": "Una, naghilamos ako. Pagkatapos, kumain ako.", "highlight": "Pagkatapos", "label": "PAGKAKASUNOD-SUNOD",
      "explain": "Sinasabi nito kung ano ang sumunod na nangyari."}),
    (3, 2, 1, "Hanapin ang Sugnay", "MAZE_SUGNAY", "Pagtukoy sa malayang sugnay sa tambalang pangungusap", 10,
     "Ang SUGNAY ay may simuno at panaguri.|Ang MALAYANG SUGNAY ay kayang tumayo nang mag-isa bilang pangungusap.",
     {"sentence": "Naglaro si Ana, at kumain si Ben.", "highlight": "Naglaro si Ana", "label": "MALAYANG SUGNAY",
      "explain": "Buo ang diwa nito at walang kasamang pangatnig."}),
    (4, 3, 102, "Detektib ng Pananda II", "MAZE_PANANDA", "Pananda sa paglilista/paglalarawan at pagkakasunod-sunod", 10,
     "Gamitin ang tamang pananda para sundan ang kuwento.|Ang 'tulad ng' at 'Halimbawa' ay ginagamit sa paglilista at paglalarawan.",
     {"sentence": "Maraming prutas sa palengke, tulad ng mangga at saging.", "highlight": "tulad ng",
      "label": "PAGLILISTA", "explain": "Ipinakikilala nito ang mga halimbawang inililista."}),
    (5, 2, 2, "Hanapin ang Tambalan", "MAZE_TAMBALAN", "Pagtukoy sa tambalang pangungusap at pangatnig", 10,
     "Ang TAMBALANG PANGUNGUSAP ay may dalawang malayang sugnay.|Pinagdurugtong sila ng PANGATNIG tulad ng at, pero, o, at kaya.",
     {"sentence": "Nagluto si Nanay, at naghugas si Tatay.", "highlight": "at", "label": "PANGATNIG",
      "explain": "Ito ang nagdudugtong sa dalawang sugnay."}),
    (6, 3, 103, "Detektib ng Pananda III", "MAZE_PANANDA", "Pananda sa paglilista/paglalarawan at pagkakasunod-sunod", 10,
     "Mas mahahaba na ang mga teksto rito.|Gamitin ang 'Sumunod' at 'Bukod dito' kung kailangan.",
     {"sentence": "Masarap ang prutas. Bukod dito, masustansiya rin ito.", "highlight": "Bukod dito",
      "label": "PAGLILISTA", "explain": "Nagdaragdag ito ng isa pang katangian."}),
    (7, 4, 1, "Buuin ang Tambalan", "BUILD_TAMBALAN", "Pagbuo ng tambalang pangungusap (may gabay)", 10,
     "Ngayon, ikaw na ang bubuo ng tambalang pangungusap!|Pagdugtungin ang dalawang sugnay gamit ang tamang pangatnig.",
     {"sentence": "Umulan nang malakas, kaya nabasa ang mga damit.", "highlight": "kaya", "label": "PANGATNIG",
      "explain": "Ang 'kaya' ay nagpapakita ng bunga ng nangyari."}),
    (8, 4, 2, "Hanapin ang Tambalan II", "MAZE_TAMBALAN", "Pagtukoy sa tambalang pangungusap at pangatnig", 10,
     "Balikan natin ang tambalang pangungusap.|Hanapin ang pangatnig o ang pangungusap na may dalawang sugnay.",
     {"sentence": "Gusto mo ba ng tinapay, o gusto mo ng kanin?", "highlight": "o", "label": "PANGATNIG",
      "explain": "Ang 'o' ay ginagamit sa pagpili."}),
    (9, 3, 2, "Detektib ng Pananda II", "MAZE_PANANDA", "Pananda sa paglilista, pagkakasunod-sunod, at pagpapaliwanag", 10,
     "May bagong pananda: para sa PAGPAPALIWANAG.|Ang 'Dahil dito,' 'Kaya naman,' at 'sapagkat' ay nagsasabi ng dahilan o bunga.",
     {"sentence": "Umulan nang malakas. Dahil dito, binaha ang kalye.", "highlight": "Dahil dito",
      "label": "PAGPAPALIWANAG", "explain": "Ipinakikita nito ang bunga ng nangyari."}),
    (10, 4, 3, "Buuin ang Tambalan II", "BUILD_TAMBALAN", "Pagbuo ng tambalang pangungusap (mas kaunting gabay)", 10,
     "Wala nang nakalagay na sugnay. Ikaw ang bahala!|Pumili ng dalawang magkaugnay na sugnay at ng tamang pangatnig.",
     {"sentence": "Nagutom si Nilo, kaya kumain siya ng tinapay.", "highlight": "kaya", "label": "PANGATNIG",
      "explain": "Ang pagkain ay bunga ng pagkagutom."}),
    (11, 4, 4, "Huling Hamon: Bumuo ng Talata", "BUILD_TALATA", "Pagbuo ng maikling talata gamit ang tambalang pangungusap", 7,
     "Ito na ang huling hamon! Bubuo ka ng sarili mong talata.|Una, bubuo ka ng mga SUGNAY mula sa PANAGURI at SIMUNO.|Pagkatapos, pagdudugtungin mo ang dalawang sugnay gamit ang PANGATNIG para maging TAMBALANG PANGUNGUSAP.|Sa wakas, aayusin mo ang mga tambalang pangungusap ayon sa pagkakasunod-sunod ng kuwento para maging TALATA.",
     {"sentence": "Una, nagwalis si Ate, at nagdilig si Kuya.", "highlight": "Una", "label": "PAGKAKASUNOD-SUNOD",
      "explain": "Ang 'Una' ay para sa unang pangyayari sa talata."}),
]

# ---------------------------------------------------------------- items
# Maze item: (prompt, display text, correct chunk, [(distractor, label, error_code)], hint1, hint2, extra_content)
S_H1, S_H2 = "Sino o ano ang pinag-uusapan sa pangungusap?", "Hanapin ang bahaging may 'ang' o 'si' sa unahan."
P_H1, P_H2 = "Ano ang sinasabi tungkol sa simuno?", "Hanapin ang bahaging nagsasabi ng kilos o katangian."
SU_H1, SU_H2 = "Alin ang may simuno at panaguri at kayang tumayo nang mag-isa?", "Huwag isama ang pangatnig tulad ng 'at,' 'pero,' o 'kaya.'"
TA_H1, TA_H2 = "Anong salita ang nagdudugtong sa dalawang sugnay?", "Ang pangatnig ay tulad ng at, pero, o, at kaya."
TB_H1, TB_H2 = "Alin ang may dalawang sugnay?", "Hanapin ang pangungusap na may pangatnig sa gitna."
SEQ_H1, SEQ_H2 = "Ano ang nauna at ano ang sumunod?", "Ang 'Una' ay sa simula, at ang 'Sa wakas' ay sa huli."
LIST_H1, LIST_H2 = "Naglilista ba o naglalarawan ang teksto?", "Ang 'tulad ng' at 'Halimbawa' ay nagpapakilala ng halimbawa."
EXP_H1, EXP_H2 = "Nagsasabi ba ang teksto ng dahilan o bunga?", "Ang 'Dahil dito' at 'Kaya naman' ay para sa bunga; ang 'dahil' at 'sapagkat' ay para sa dahilan."

SEQ, LIST, EXP = "PAGKAKASUNOD-SUNOD", "PAGLILISTA", "PAGPAPALIWANAG"

BAHAGI = [
    ("Ano ang SIMUNO?", "____ ay naglalaro sa parke.", "Ang mga bata",
     [("ay naglalaro", "PANAGURI", "BAHAGI_SWAP"), ("sa parke", "BAHAGI NG PANAGURI", "BAHAGI_SWAP")], S_H1, S_H2),
    ("Ano ang PANAGURI?", "Si Lola ____.", "ay nagluluto ng adobo",
     [("Si Lola", "SIMUNO", "BAHAGI_SWAP"), ("ng adobo", "BAHAGI NG PANAGURI", "BAHAGI_INCOMPLETE")], P_H1, P_H2),
    ("Ano ang SIMUNO?", "____ ay natutulog sa sofa.", "Ang pusa",
     [("ay natutulog", "PANAGURI", "BAHAGI_SWAP"), ("sa sofa", "BAHAGI NG PANAGURI", "BAHAGI_SWAP")], S_H1, S_H2),
    ("Ano ang PANAGURI?", "Si Ben ____.", "ay nagbabasa ng aklat",
     [("Si Ben", "SIMUNO", "BAHAGI_SWAP"), ("ng aklat", "BAHAGI NG PANAGURI", "BAHAGI_INCOMPLETE")], P_H1, P_H2),
    ("Ano ang SIMUNO?", "Masayang umaawit ____.", "ang mga ibon",
     [("Masayang umaawit", "PANAGURI", "BAHAGI_SWAP"), ("umaawit", "BAHAGI NG PANAGURI", "BAHAGI_SWAP")], S_H1, S_H2),
    ("Ano ang PANAGURI?", "____ ang aming silid-aralan.", "Malinis",
     [("ang aming silid-aralan", "SIMUNO", "BAHAGI_SWAP"), ("silid-aralan", "BAHAGI NG SIMUNO", "BAHAGI_SWAP")], P_H1, P_H2),
]

PANANDA_1 = [
    ("Anong pananda ang bagay?", "____, maghugas ka ng kamay. Pagkatapos, kumain ka na.", "Una",
     [("Sa wakas", SEQ, "PANANDA_WRONG_ORDER"), ("Pagkatapos", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Una, nagising ako. ____, naligo ako. Sa wakas, pumasok ako sa paaralan.", "Pagkatapos",
     [("Una", SEQ, "PANANDA_WRONG_ORDER"), ("Sa wakas", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Una, nagtanim kami ng buto. Pagkatapos, dinilig namin ito. ____, tumubo ang halaman.", "Sa wakas",
     [("Una", SEQ, "PANANDA_WRONG_ORDER"), ("Pagkatapos", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Maraming prutas sa palengke, ____ mangga, saging, at pakwan.", "tulad ng",
     [("pagkatapos", SEQ, "PANANDA_WRONG_TYPE"), ("sa wakas", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "Masipag si Ana. ____, tumutulong siya sa paglilinis ng bahay.", "Halimbawa",
     [("Sa wakas", SEQ, "PANANDA_WRONG_TYPE"), ("Una", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "Dalawa ang alaga ko. ____ ay aso, at ang ikalawa ay pusa.", "Ang una",
     [("Sa wakas", SEQ, "PANANDA_WRONG_ORDER"), ("Pagkatapos", SEQ, "PANANDA_WRONG_ORDER")], LIST_H1, LIST_H2),
]

SUGNAY = [
    ("Alin ang MALAYANG SUGNAY?", "Naglaro si Ana, at kumain si Ben.", "Naglaro si Ana",
     [("at kumain si Ben", "MAY PANGATNIG", "SUGNAY_INCLUDES_PANGATNIG"), ("si Ben", "PARIRALA", "SUGNAY_INCOMPLETE")], SU_H1, SU_H2),
    ("Alin ang MALAYANG SUGNAY?", "Umuulan sa labas, kaya nanatili kami sa bahay.", "Umuulan sa labas",
     [("kaya nanatili kami", "MAY PANGATNIG", "SUGNAY_INCLUDES_PANGATNIG"), ("sa bahay", "PARIRALA", "SUGNAY_INCOMPLETE")], SU_H1, SU_H2),
    ("Alin ang MALAYANG SUGNAY?", "Gusto ko ng saging, pero gusto ni Lito ng mangga.", "Gusto ko ng saging",
     [("pero gusto ni Lito", "MAY PANGATNIG", "SUGNAY_INCLUDES_PANGATNIG"), ("ng mangga", "PARIRALA", "SUGNAY_INCOMPLETE")], SU_H1, SU_H2),
    ("Alin ang MALAYANG SUGNAY?", "Maaga akong natulog, kaya maaga akong nagising.", "Maaga akong natulog",
     [("kaya maaga akong nagising", "MAY PANGATNIG", "SUGNAY_INCLUDES_PANGATNIG"), ("akong nagising", "PARIRALA", "SUGNAY_INCOMPLETE")], SU_H1, SU_H2),
    ("Alin ang MALAYANG SUGNAY?", "Kumakanta si Mila, at sumasayaw si Rosa.", "Kumakanta si Mila",
     [("at sumasayaw si Rosa", "MAY PANGATNIG", "SUGNAY_INCLUDES_PANGATNIG"), ("si Rosa", "PARIRALA", "SUGNAY_INCOMPLETE")], SU_H1, SU_H2),
    ("Alin ang MALAYANG SUGNAY?", "Mainit ang araw, kaya uminom kami ng tubig.", "Mainit ang araw",
     [("kaya uminom kami", "MAY PANGATNIG", "SUGNAY_INCLUDES_PANGATNIG"), ("ng tubig", "PARIRALA", "SUGNAY_INCOMPLETE")], SU_H1, SU_H2),
]


def tambalan_a(sentence, marker, others):
    return ("Ano ang PANGATNIG?", sentence, marker,
            [(w, lbl, "TAMBALAN_NOT_PANGATNIG") for w, lbl in others], TA_H1, TA_H2)


def tambalan_b(sentences, correct_no):
    text = "  ".join(f"{i}) {s}" for i, s in enumerate(sentences, start=1))
    wrong = [str(i) for i in range(1, 4) if i != correct_no]
    return ("Alin ang TAMBALANG PANGUNGUSAP? (Kainin ang numero)", text, str(correct_no),
            [(w, "PAYAK NA PANGUNGUSAP", "TAMBALAN_IS_PAYAK") for w in wrong], TB_H1, TB_H2, {"variant": "B"})


TAMBALAN_1 = [
    tambalan_a("Nagluto si Nanay, ____ naghugas si Tatay ng pinggan.", "at", [("Nagluto", "PANDIWA"), ("si Nanay", "SIMUNO")]),
    tambalan_a("Pagod na si Kuya, ____ tumutulong pa rin siya.", "pero", [("Pagod", "PANG-URI"), ("tumutulong", "PANDIWA")]),
    tambalan_a("Malakas ang hangin, ____ isinara namin ang bintana.", "kaya", [("hangin", "PANGNGALAN"), ("bintana", "PANGNGALAN")]),
    tambalan_b(["Ang aso ay tumatahol.", "Kumain ako, at uminom ako ng gatas.", "Masaya ang mga bata."], 2),
    tambalan_b(["Nagbasa si Lisa, pero natulog si Paolo.", "Mabango ang bulaklak.", "Nagwawalis si Lolo."], 1),
    tambalan_b(["Maganda ang langit.", "Lumipad ang ibon.", "Umulan nang malakas, kaya binaha ang daan."], 3),
]

TAMBALAN_2 = [
    tambalan_a("Gusto mo ba ng tinapay, ____ gusto mo ng kanin?", "o", [("tinapay", "PANGNGALAN"), ("kanin", "PANGNGALAN")]),
    tambalan_a("Nag-aral nang mabuti si Carlo, ____ pumasa siya.", "kaya", [("mabuti", "PANG-ABAY"), ("pumasa", "PANDIWA")]),
    tambalan_a("Maliit ang bahay nila, ____ malinis ito.", "pero", [("Maliit", "PANG-URI"), ("malinis", "PANG-URI")]),
    tambalan_b(["Naglaba si Ate, at nagluto si Kuya.", "Malamig ang hangin.", "Tumakbo ang kabayo."], 1),
    tambalan_b(["Masarap ang mangga.", "Pupunta ka ba sa plasa, o mananatili ka sa bahay?", "Nagsulat si Nina."], 2),
    tambalan_b(["Matangkad si Jose.", "Nagtanim ang magsasaka.", "Gutom na ako, kaya kumain ako ng tinapay."], 3),
]

PANANDA_2 = [
    ("Anong pananda ang bagay?", "Una, kumuha ka ng papel. ____, gumuhit ka ng bilog. Sa wakas, kulayan mo ito.", "Pagkatapos",
     [("Una", SEQ, "PANANDA_WRONG_ORDER"), ("Sa wakas", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Tatlo ang paborito kong laro: ____, patintero; ikalawa, tumbang preso; at ikatlo, sipa.", "una",
     [("sa wakas", SEQ, "PANANDA_WRONG_ORDER"), ("pagkatapos", SEQ, "PANANDA_WRONG_ORDER")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "Una, binuksan ko ang aklat. Pagkatapos, binasa ko ang kuwento. ____, isinara ko ito.", "Sa wakas",
     [("Una", SEQ, "PANANDA_WRONG_ORDER"), ("Pagkatapos", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Maraming hayop sa bukid, ____ kalabaw, baka, at kambing.", "tulad ng",
     [("pagkatapos", SEQ, "PANANDA_WRONG_TYPE"), ("sa wakas", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "Mabait na bata si Leo. ____, nagbibigay siya ng baon sa kaklase.", "Halimbawa",
     [("Sa wakas", SEQ, "PANANDA_WRONG_TYPE"), ("Una", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "____, nagising ang mga manok. Pagkatapos, tumilaok sila. Sa wakas, sumikat ang araw.", "Una",
     [("Pagkatapos", SEQ, "PANANDA_WRONG_ORDER"), ("Sa wakas", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
]

PANANDA_3 = [
    ("Anong pananda ang bagay?", "Una, naghanda kami ng mga gamit. ____, sumakay kami ng bus.", "Sumunod",
     [("Sa wakas", SEQ, "PANANDA_WRONG_ORDER"), ("Una", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Masarap ang prutas. ____, masustansiya rin ito.", "Bukod dito",
     [("Una", SEQ, "PANANDA_WRONG_TYPE"), ("Sa wakas", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "Una, nagtimpla si Nanay ng gatas. Pagkatapos, ibinuhos niya ito sa baso. ____, ininom ko ito.", "Sa wakas",
     [("Una", SEQ, "PANANDA_WRONG_ORDER"), ("Bukod dito", LIST, "PANANDA_WRONG_TYPE")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Maraming gulay sa hardin, ____ talong, kamatis, at okra.", "tulad ng",
     [("sa wakas", SEQ, "PANANDA_WRONG_TYPE"), ("pagkatapos", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
    ("Anong pananda ang bagay?", "____, nagpainit kami ng tubig. Sumunod, nagtimpla kami ng kape para kay Lolo.", "Una",
     [("Bukod dito", LIST, "PANANDA_WRONG_TYPE"), ("Sa wakas", SEQ, "PANANDA_WRONG_ORDER")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Matulungin si Mara. ____, inaalagaan niya ang kanyang bunsong kapatid.", "Halimbawa",
     [("Una", SEQ, "PANANDA_WRONG_TYPE"), ("Sa wakas", SEQ, "PANANDA_WRONG_TYPE")], LIST_H1, LIST_H2),
]

PANANDA_4 = [
    ("Anong pananda ang bagay?", "Umulan nang malakas kagabi. ____, binaha ang aming kalye.", "Dahil dito",
     [("Una", SEQ, "PANANDA_WRONG_TYPE"), ("Halimbawa", LIST, "PANANDA_WRONG_TYPE")], EXP_H1, EXP_H2),
    ("Anong pananda ang bagay?", "Hindi kami nakapaglaro sa labas ____ maputik ang palaruan.", "sapagkat",
     [("una", SEQ, "PANANDA_WRONG_TYPE"), ("sa wakas", SEQ, "PANANDA_WRONG_TYPE")], EXP_H1, EXP_H2),
    ("Anong pananda ang bagay?", "Nag-ensayo nang mabuti ang koponan. ____, nanalo sila sa paligsahan.", "Kaya naman",
     [("Una", SEQ, "PANANDA_WRONG_TYPE"), ("Halimbawa", LIST, "PANANDA_WRONG_TYPE")], EXP_H1, EXP_H2),
    ("Anong pananda ang bagay?", "Una, binasa namin ang tula. ____, sinagot namin ang mga tanong.", "Pagkatapos",
     [("Dahil dito", EXP, "PANANDA_WRONG_TYPE"), ("Sapagkat", EXP, "PANANDA_WRONG_TYPE")], SEQ_H1, SEQ_H2),
    ("Anong pananda ang bagay?", "Masipag mag-aral si Pia. ____, mataas ang kanyang marka.", "Dahil dito",
     [("Una", SEQ, "PANANDA_WRONG_TYPE"), ("Sa wakas", SEQ, "PANANDA_WRONG_TYPE")], EXP_H1, EXP_H2),
    ("Anong pananda ang bagay?", "Nagdala ng payong si Tom ____ makulimlim ang langit.", "dahil",
     [("una", SEQ, "PANANDA_WRONG_TYPE"), ("bukod dito", LIST, "PANANDA_WRONG_TYPE")], EXP_H1, EXP_H2),
]

MARKERS = ["at", "pero", "o", "kaya"]
REL_HINT2 = {
    "at": "Ang 'at' ay para sa pagdaragdag.",
    "pero": "Ang 'pero' ay para sa magkasalungat na ideya.",
    "o": "Ang 'o' ay para sa pagpili.",
    "kaya": "Ang 'kaya' ay para sa bunga.",
}

# Build item (guided): (first clause, prompt hint, correct clause, marker, [distractor clauses])
BUILD_GUIDED = [
    ("Umulan nang malakas", "Ipakita ang DAHILAN at BUNGA.", "nabasa ang mga damit", "kaya",
     ["kumain kami ng mangga", "masaya ang mga bata"]),
    ("Gusto kong maglaro", "Ipakita ang PAGSALUNGAT.", "kailangan kong mag-aral", "pero",
     ["mainit ang kape", "tumilaok ang manok"]),
    ("Nagwalis si Ate", "Ipakita ang PAGDARAGDAG.", "nagdilig si Kuya", "at",
     ["lumipad ang eroplano", "maasim ang kalamansi"]),
    ("Pupunta ka ba sa parke", "Ipakita ang PAGPILI.", "mananatili ka sa bahay", "o",
     ["kumikislap ang bituin", "malakas ang ulan"]),
]

# Build item (less guidance): (clauses[4], [accepted (i1, marker, i2)])
BUILD_OPEN = [
    (["Nagutom si Nilo", "kumain siya ng tinapay", "lumangoy ang isda", "maganda ang bulaklak"], [(0, "kaya", 1)]),
    (["Mabigat ang bag", "binuhat pa rin ito ni Lea", "malamig ang yelo", "tumunog ang kampana"], [(0, "pero", 1)]),
    (["Naglinis ng bakuran si Tatay", "nagluto ng hapunan si Nanay", "kumakahol ang aso", "matamis ang asukal"],
     [(0, "at", 1), (1, "at", 0)]),
    (["Maglalaro ba tayo ng sipa", "maglalaro ba tayo ng patintero", "maliwanag ang buwan", "malambot ang unan"],
     [(0, "o", 1), (1, "o", 0)]),
]

PARA_MARKERS = ["Una", "Pagkatapos", "Sa wakas", "Dahil dito"]
# Paragraph: (title, [s1, s2_with___, s3], missing pangatnig, off-topic sentence)
PARAGRAPHS = [
    ("Ang Aming Paglilinis ng Bakuran",
     ["nagwalis si Ate, at nagdilig si Kuya.", "pinulot namin ang mga dahon, ___ itinapon namin ito sa basurahan.",
      "nagpahinga kami, at uminom kami ng malamig na juice."], "at", "masarap ang pansit sa kaarawan ni Lola."),
    ("Ang Paghahanda sa Paaralan",
     ["naligo ako, at nagbihis ako ng uniporme.", "kumain ako ng almusal, ___ nagsipilyo ako.",
      "sumakay ako ng dyip, kaya maaga akong nakarating sa paaralan."], "at", "malalaki ang alon sa dagat."),
    ("Ang Pagtatanim sa Hardin",
     ["naghukay si Tatay, at naglagay ako ng buto.", "tinabunan namin ito ng lupa, ___ dinilig namin.",
      "naghugas kami ng kamay, at umupo kami sa lilim."], "at", "mabilis tumakbo ang kabayo sa karera."),
]

# Staged final challenge (level 11). One story per session, 7 steps:
#   for each of 3 sentences: (a) build 2 sugnay from panaguri + simuno, (b) join them with a pangatnig;
#   then (c) arrange the 3 tambalang pangungusap into a paragraph in story order (no pananda: the focus is
#   on tambalang pangungusap).
# Sentence: (pangatnig, (panaguri1, simuno1), (panaguri2, simuno2), simuno can be swapped, fragment distractor)
# Pieces are lowercase (except names) so capital letters don't give the answer away.
STORIES = [
    ("Ang Aming Paglilinis ng Bakuran", [
        ("at", ("kumuha ng walis", "si Ate"), ("kumuha ng kalaykay", "si Kuya"), True, "ng walis"),
        ("kaya", ("nagwalis ng mga dahon", "ang magkapatid"), ("luminis", "ang aming bakuran"), False, "ng mga dahon"),
        ("pero", ("napagod", "ang magkapatid"), ("natuwa", "si Nanay"), True, "nang husto"),
    ], "lumangoy ang mga isda, at sumisid ang mga pawikan."),
    ("Ang Paghahanda sa Paaralan", [
        ("at", ("naligo", "si Lito"), ("nagluto ng almusal", "si Nanay"), True, "ng almusal"),
        ("pero", ("malakas", "ang ulan"), ("may dalang payong", "si Lito"), False, "ng payong"),
        ("kaya", ("tumunog", "ang kampana"), ("pumasok sa silid-aralan", "ang mga bata"), False, "sa silid-aralan"),
    ], "mabilis tumakbo ang kabayo, at malakas humiyaw ang mga tao."),
    ("Ang Pagtatanim sa Hardin", [
        ("at", ("naghukay ng lupa", "si Tatay"), ("nagdala ng mga buto", "si Ana"), True, "ng lupa"),
        ("kaya", ("tuyo", "ang lupa"), ("nagbuhos ng tubig", "si Ana"), False, "ng tubig"),
        ("kaya", ("sumikat", "ang araw"), ("tumubo", "ang maliliit na halaman"), False, "sa hardin"),
    ], "masarap ang pansit sa kaarawan ni Lola, at maraming bisita."),
]
SUGNAY_H1 = "Ang SIMUNO ang pinag-uusapan. Madalas itong may 'ang' o 'si' sa unahan."
SUGNAY_H2 = "Ang PANAGURI ang nagsasabi tungkol sa simuno. Itanong: ano ang ginawa o ano ang katangian ng simuno?"


def cap(text):
    return text[:1].upper() + text[1:]


def build_all():
    lines = ["-- AUTO-GENERATED by database/tools/generate_seed.py. Do not edit by hand.", "BEGIN;"]
    for k, v, d in SETTINGS:
        lines.append(f"INSERT INTO system_setting (key, value, description) VALUES ({q(k)}, {q(v)}, {q(d)});")
    for code, act, msg, gen in ERROR_CODES:
        lines.append(f"INSERT INTO error_code (code, activity_type, message, is_general) VALUES ({q(code)}, {q(act)}, {q(msg)}, {q(gen)});")
    for i in ISLANDS:
        lines.append(f"INSERT INTO island (id, number, name, grading_period) VALUES ({', '.join(q(x) for x in i)});")
    for lv in LEVELS:
        lines.append("INSERT INTO level (id, island_id, order_no, title, activity_type, competency, items_per_session, "
                     f"intro_text, worked_example, is_active) VALUES ({', '.join(q(x) for x in lv)}, "
                     f"{q(lv[0] not in INACTIVE_LEVELS)});")

    ids = {"item": 0, "piece": 0, "answer": 0, "hint": 0}

    def nid(kind):
        ids[kind] += 1
        return ids[kind]

    def add_item(level_id, item_type, prompt, content):
        iid = nid("item")
        lines.append(f"INSERT INTO item (id, level_id, item_type, prompt, content) VALUES ({iid}, {level_id}, {q(item_type)}, {q(prompt)}, {q(content)});")
        return iid

    def add_piece(item_id, text, role, label=None, err=None):
        pid = nid("piece")
        lines.append(f"INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES ({pid}, {item_id}, {q(text)}, {q(role)}, {q(label)}, {q(err)});")
        return pid

    def add_answer(item_id, arrangement, explanation):
        lines.append(f"INSERT INTO accepted_answer (id, item_id, arrangement, explanation) VALUES ({nid('answer')}, {item_id}, {q(arrangement)}, {q(explanation)});")

    def add_hints(item_id, h1, h2):
        lines.append(f"INSERT INTO hint (id, item_id, hint_level, text) VALUES ({nid('hint')}, {item_id}, 1, {q(h1)});")
        lines.append(f"INSERT INTO hint (id, item_id, hint_level, text) VALUES ({nid('hint')}, {item_id}, 2, {q(h2)});")

    maze_sets = {1: (BAHAGI, "SIMUNO/PANAGURI"), 2: (PANANDA_1, "PANANDA"), 3: (SUGNAY, "MALAYANG SUGNAY"),
                 4: (PANANDA_2, "PANANDA"), 5: (TAMBALAN_1, "PANGATNIG"), 6: (PANANDA_3, "PANANDA"),
                 8: (TAMBALAN_2, "PANGATNIG"), 9: (PANANDA_4, "PANANDA")}
    for level_id, (items, default_label) in maze_sets.items():
        for entry in items:
            prompt, text, correct, distractors, h1, h2 = entry[:6]
            extra = entry[6] if len(entry) > 6 else {}
            content = {"text": text, **extra}
            iid = add_item(level_id, "MAZE", prompt, content)
            correct_label = "TAMBALANG PANGUNGUSAP" if extra.get("variant") == "B" else (
                "SIMUNO" if "SIMUNO" in prompt else "PANAGURI" if "PANAGURI" in prompt else default_label)
            cid = add_piece(iid, correct, "CHUNK", correct_label, None)
            for d_text, d_label, d_err in distractors:
                add_piece(iid, d_text, "CHUNK", d_label, d_err)
            add_answer(iid, {"pieceId": cid}, f"Ang '{correct}' ang tamang sagot.")
            add_hints(iid, h1, h2)

    # Level 7: guided construction
    for first, hint_text, correct, marker, distractors in BUILD_GUIDED:
        iid_placeholder = ids["item"] + 1
        content = {"guided": True, "hint": hint_text}
        iid = add_item(7, "BUILD_TAMBALAN", "Buuin ang tambalang pangungusap.", content)
        assert iid == iid_placeholder
        c1 = add_piece(iid, first, "CLAUSE", "MALAYANG SUGNAY")
        c2 = add_piece(iid, correct, "CLAUSE", "MALAYANG SUGNAY")
        for d in distractors:
            add_piece(iid, d, "CLAUSE", "MALAYANG SUGNAY")
        marker_ids = {m: add_piece(iid, m, "MARKER", "PANGATNIG") for m in MARKERS}
        lines.append(f"UPDATE item SET content = {q({**content, 'preplacedClauseId': c1})} WHERE id = {iid};")
        add_answer(iid, {"clause1": c1, "marker": marker_ids[marker], "clause2": c2},
                   f"{first}, {marker} {correct}.")
        add_hints(iid, "Anong pangatnig ang nagpapakita ng ugnayan ng dalawang sugnay?", REL_HINT2[marker])

    # Level 10: open construction
    for clauses, accepted in BUILD_OPEN:
        iid = add_item(10, "BUILD_TAMBALAN", "Buuin ang tambalang pangungusap.", {"guided": False})
        cids = [add_piece(iid, c, "CLAUSE", "MALAYANG SUGNAY") for c in clauses]
        marker_ids = {m: add_piece(iid, m, "MARKER", "PANGATNIG") for m in MARKERS}
        for a, m, b in accepted:
            add_answer(iid, {"clause1": cids[a], "marker": marker_ids[m], "clause2": cids[b]},
                       f"{clauses[a]}, {m} {clauses[b]}.")
        add_hints(iid, "Aling dalawang sugnay ang tungkol sa iisang pangyayari?", REL_HINT2[accepted[0][1]])

    # Level 11: paragraph
    for title, sentences, missing, off_topic in PARAGRAPHS:
        iid = add_item(11, "BUILD_TALATA", "Bumuo ng talata.", {"title": title})
        sids = [add_piece(iid, s, "SENTENCE", "TAMBALANG PANGUNGUSAP") for s in sentences]
        off = add_piece(iid, off_topic, "SENTENCE", "HINDI KASAMA SA KUWENTO", "TALATA_OFF_TOPIC")
        mids = {m: add_piece(iid, m, "MARKER", "PANANDA") for m in PARA_MARKERS}
        pangatnig = {m: add_piece(iid, m, "CHUNK", "PANGATNIG") for m in ["at", "pero", "o"]}
        lines.append(f"UPDATE item SET content = {q({'title': title, 'missingSentenceId': sids[1]})} WHERE id = {iid};")
        arrangement = {
            "rows": [{"marker": mids["Una"], "sentence": sids[0]},
                     {"marker": mids["Pagkatapos"], "sentence": sids[1]},
                     {"marker": mids["Sa wakas"], "sentence": sids[2]}],
            "missing": pangatnig[missing],
            "offTopic": off,
        }
        add_answer(iid, arrangement, "Una, " + sentences[0] + " Pagkatapos, " + sentences[1].replace("___", missing)
                   + " Sa wakas, " + sentences[2])
        add_hints(iid, "Ano ang unang nangyari sa kuwento?", "Ang 'Sa wakas' ay para sa huling pangyayari.")
        # Replaced by the staged challenge below; kept (inactive) so past answers still point to real items.
        lines.append(f"UPDATE item SET is_active = FALSE WHERE id = {iid};")

    # Level 11: staged final challenge (sugnay -> tambalang pangungusap -> talata)
    for set_no, (title, sentences, off_topic) in enumerate(STORIES, start=1):
        step = 0
        built = []
        for marker, (p1, s1), (p2, s2), swappable, fragment in sentences:
            # (a) Build two sugnay from panaguri + simuno
            step += 1
            iid = add_item(11, "BUILD_SUGNAY", f"Hakbang {step} ng 7: Bumuo ng dalawang sugnay mula sa panaguri at simuno.",
                           {"set": set_no, "step": step, "title": title})
            pp1 = add_piece(iid, p1, "CHUNK", "PANAGURI")
            ss1 = add_piece(iid, s1, "CHUNK", "SIMUNO")
            pp2 = add_piece(iid, p2, "CHUNK", "PANAGURI")
            ss2 = add_piece(iid, s2, "CHUNK", "SIMUNO")
            add_piece(iid, fragment, "CHUNK", "BAHAGI LANG", "SUGNAY_INCOMPLETE")
            add_answer(iid, {"sugnay": [{"panaguri": pp1, "simuno": ss1}, {"panaguri": pp2, "simuno": ss2}]},
                       f"{cap(p1)} {s1}. {cap(p2)} {s2}.")
            if swappable:
                add_answer(iid, {"sugnay": [{"panaguri": pp1, "simuno": ss2}, {"panaguri": pp2, "simuno": ss1}]},
                           f"{cap(p1)} {s2}. {cap(p2)} {s1}.")
            add_hints(iid, SUGNAY_H1, SUGNAY_H2)

            # (b) Join the two sugnay with a pangatnig
            step += 1
            clause1, clause2 = f"{p1} {s1}", f"{p2} {s2}"
            iid = add_item(11, "BUILD_TAMBALAN", f"Hakbang {step} ng 7: Pagdugtungin ang dalawang sugnay gamit ang angkop na pangatnig.",
                           {"set": set_no, "step": step, "title": title, "guided": False})
            c1 = add_piece(iid, clause1, "CLAUSE", "MALAYANG SUGNAY")
            c2 = add_piece(iid, clause2, "CLAUSE", "MALAYANG SUGNAY")
            marker_ids = {m: add_piece(iid, m, "MARKER", "PANGATNIG") for m in MARKERS}
            add_answer(iid, {"clause1": c1, "marker": marker_ids[marker], "clause2": c2},
                       f"{cap(clause1)}, {marker} {clause2}.")
            if marker != "kaya":  # with 'kaya' the cause must come first
                add_answer(iid, {"clause1": c2, "marker": marker_ids[marker], "clause2": c1},
                           f"{cap(clause2)}, {marker} {clause1}.")
            add_hints(iid, "Anong pangatnig ang nagpapakita ng ugnayan ng dalawang sugnay?", REL_HINT2[marker])
            built.append(f"{clause1}, {marker} {clause2}.")

        # (c) Arrange the three tambalang pangungusap into a paragraph
        step += 1
        iid = add_item(11, "BUILD_TALATA", "Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.",
                       {"set": set_no, "step": step, "title": title, "sentencesOnly": True})
        sids = [add_piece(iid, sentence, "SENTENCE", "TAMBALANG PANGUNGUSAP") for sentence in built]
        off = add_piece(iid, off_topic, "SENTENCE", "HINDI KASAMA SA KUWENTO", "TALATA_OFF_TOPIC")
        # No pananda in the final challenge. Their piece ids stay reserved so every later id matches
        # databases that already ran migration 002.
        for _ in PARA_MARKERS:
            nid("piece")
        add_answer(iid, {"rows": [{"sentence": sids[0]}, {"sentence": sids[1]}, {"sentence": sids[2]}],
                         "offTopic": off},
                   " ".join(cap(b) for b in built))
        add_hints(iid, "Ano ang unang nangyari sa kuwento?",
                  "Basahin ang bawat tambalang pangungusap. Alin ang nangyari sa simula, sa gitna, at sa huli?")

    # Avatar items and badges
    avatar_items = [
        (1, "HAT_TOPHAT", "Sumbrero", "HAT", "🎩"),
        (2, "HAT_SALAKOT", "Salakot", "HAT", "👒"),
        (3, "FACE_SHADES", "Salamin sa Araw", "FACE", "🕶️"),
        (4, "FACE_FLOWER", "Bulaklak", "FACE", "🌺"),
        (5, "BACK_MEDAL", "Medalya", "BACK", "🥇"),
        (6, "HAT_CROWN", "Korona", "HAT", "👑"),
        (7, "BACK_CAPE", "Kapa", "BACK", "🧣"),
        (8, "BACK_BACKPACK", "Bag", "BACK", "🎒"),
        (9, "BACK_TOOLBOX", "Kahon ng Gamit", "BACK", "🧰"),
        (10, "FACE_MAGNIFIER", "Lente", "FACE", "🔍"),
    ]
    for a in avatar_items:
        lines.append(f"INSERT INTO avatar_item (id, code, name, slot, image_url) VALUES ({', '.join(q(x) for x in a)});")
    badges = [
        (1, "UNANG_HAKBANG", "Unang Hakbang", "Tapusin ang unang antas", {"type": "FIRST_CLEAR"}, 1),
        (2, "KAMPEON_ISLA_1", "Kampeon ng Isla 1", "Tapusin ang lahat ng antas sa Isla 1", {"type": "CLEAR_ISLAND", "island": 1}, 2),
        (3, "KAMPEON_ISLA_2", "Kampeon ng Isla 2", "Tapusin ang lahat ng antas sa Isla 2", {"type": "CLEAR_ISLAND", "island": 2}, 3),
        (4, "KAMPEON_ISLA_3", "Kampeon ng Isla 3", "Tapusin ang lahat ng antas sa Isla 3", {"type": "CLEAR_ISLAND", "island": 3}, 4),
        (5, "KAMPEON_ISLA_4", "Kampeon ng Isla 4", "Tapusin ang lahat ng antas sa Isla 4", {"type": "CLEAR_ISLAND", "island": 4}, 5),
        (6, "TATLONG_BITUIN", "Tatlong Bituin", "Makakuha ng 3 bituin sa isang antas", {"type": "THREE_STARS"}, 6),
        (7, "KAYA_KO_MAG_ISA", "Kaya Ko Mag-isa", "Tapusin ang isang antas nang walang hint", {"type": "NO_HINT_CLEAR"}, 7),
        (8, "MATIYAGA", "Matiyaga", "Ulitin ang isang antas at dagdagan ang bituin", {"type": "IMPROVE_STARS"}, 8),
        (9, "TAGABUO", "Tagabuo", "Makabuo ng 10 tamang tambalang pangungusap", {"type": "BUILD_COUNT", "count": 10}, 9),
        (10, "DETEKTIB", "Detektib", "Tapusin ang lahat ng Detektib ng Pananda", {"type": "CLEAR_ACTIVITY", "activity": "MAZE_PANANDA"}, 10),
    ]
    for b in badges:
        lines.append("INSERT INTO badge (id, code, name, criteria_text, criteria_rule, avatar_item_id) "
                     f"VALUES ({', '.join(q(x) for x in b)});")
    lines.append("COMMIT;")
    OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"Wrote {OUT} ({ids['item']} items, {ids['piece']} pieces, {ids['answer']} answers, {ids['hint']} hints)")


if __name__ == "__main__":
    build_all()
