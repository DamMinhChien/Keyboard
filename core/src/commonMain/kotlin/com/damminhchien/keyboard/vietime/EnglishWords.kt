package com.damminhchien.keyboard.vietime

/**
 * Từ tiếng Anh thông dụng mà Telex biến thành chữ không phải âm tiết tiếng Việt ("more" -> "moẻ",
 * "class" -> "clas"), nên giữ nguyên chữ đã gõ. Từ ra âm tiết có thật ("of" -> "ò", "this" -> "thí") không nằm ở đây.
 * Lọc từ 2.000 từ phổ biến nhất của wordfreq (CC BY-SA 4.0), xem `EnglishWordsTelexTest`; cộng thêm các từ có chữ đôi
 * ss, ff, rr, xx, jj ("error", "mirror") trong 20.000 từ phổ biến nhất.
 */
internal val ENGLISH_KEPT_AS_TYPED: Set<String> = """
    affair affairs affect affected affecting affection affectionate affects affidavit affiliate
    affiliated affiliates affiliation affinity affirmative affirmed afflicted affluent afford
    affordable afforded arrange arranged arrangement arrangements arranging array arrays arrest
    arrested arresting arrests arrival arrivals arrive arrived arrives arriving arrogance arrogant
    arrow arrows assad assam assange assassin assassinated assassination assassins assault assaulted
    assaulting assaults assay assemble assembled assemblies assembling assembly assert asserted
    asserting assertion assertions asserts asses assess assessed assessing assessment assessments
    asset assets asshole assholes assign assigned assigning assignment assignments assist assistance
    assistant assistants assisted assisting assists associate associated associates association
    associations assorted assume assumed assumes assuming assumption assumptions assurance
    assurances assure assured aussie baffled barracks barrage barred barrel barrels barren barrett
    barrier barriers barring barrister barrow barry basic basis bass before berries berry borrow
    borrowed borrowers borrowing boss bosses buff buffalo buffer buffet buffy burr burrows caffeine
    carriage carriages carrie carried carrier carriers carries carroll carrot carrots carry carrying
    cass cassette cassidy cassie chassis cherries cherry chess chief choose coefficient coffee
    coffin correct corrected correcting correction correctional corrections corrective correctly
    correctness correlated correlation correspond correspondence correspondent correspondents
    corresponding corresponds corridor corridors corrosion corrupt corrupted corruption costs cuff
    currencies currency current currently currents curriculum curry darren darryl data deep deferred
    depressed depressing depression depressive derrick dessert desserts diarrhea died differ
    differed difference differences different differential differentiate differentiated
    differentiation differently differing differs difficult difficulties difficulty diffuse
    diffusion dissatisfaction dissatisfied dissent dissertation dissolution dissolve dissolved
    dossier duff duffy during eff effect effected effective effectively effectiveness effects
    efficacy efficiency efficient efficiently effort efforts err errands erratic error errors essay
    essays essence essential essentially essentials essex excess excessive excessively express
    expressed expresses expressing expression expressions expressive expressly garrett garrison
    garry geoff geoffrey gerrard gerry gets giraffe gossip guerrilla guess guessed guessing harass
    harassed harassing harassment harriet harrington harris harrison harry hassan hassle herrera
    herring hoffman horrendous horrible horribly horrid horrific horrified horrifying horror horrors
    huffington hurricane hurricanes hurry hussain hussein irrational irregular irregularities
    irrelevant irresistible irrespective irresponsible irreversible irrigation irritated irritating
    irritation issuance issue issued issues issuing keep kerr kerry kiss kissed kisses kissing larry
    less lessen lesser lesson lessons lies life lorraine losing losses lower marriage marriages
    married marries marriott marrow marrying mass massachusetts massacre massage masses massive
    massively meet merrill merry mess message messages messaging messed messenger messi messiah
    messing messy mirror mirrored mirrors miss missed misses missile missiles missing mission
    missionaries missionary missions mississippi missouri morris morrison morrow moss muffin murray
    music narrated narration narrative narratives narrator narrow narrowed narrower narrowly nassau
    necessarily necessary necessities necessity ness nissan norris offence offences offend offended
    offender offenders offending offense offenses offensive offer offered offering offerings offers
    office officer officers offices official officially officials offline offs offseason offset
    offshore offspring parrot parry pass passage passages passed passenger passengers passes passing
    passion passionate passionately passions passive passport passports password passwords
    performance perry person photo piece pierre piss pissed pisses pissing possess possessed
    possesses possessing possession possessions possibilities possibility possible possibly power
    powers puff pussy quarrel quarry recess recession referral referred referring repression
    resurrection riff rise ross rossi russ russell russia russian russians session sessions sierra
    sorrow sorry suffer suffered suffering suffers suffice sufficient sufficiently suffolk suffrage
    surreal surrender surrendered surrey surrogate surround surrounded surrounding surroundings
    surrounds sussex tariff tariffs terra terrace terraces terrain terrestrial terrible terribly
    terrific terrified terrifying territorial territories territory terror terrorism terrorist
    terrorists terry therefore things tiffany tissue tissues tomorrow torrent torres toss tossed
    tossing traffic trafficking trafford truss turret users uses using ussr vessel vessels yes
""".split(Regex("\\s+")).filter { it.isNotEmpty() }.toSet()
