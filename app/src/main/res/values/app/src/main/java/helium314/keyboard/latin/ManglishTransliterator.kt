package helium314.keyboard.latin

object ManglishTransliterator {

    private val independentVowels = linkedMapOf(
        "aa" to "ആ", "ee" to "ഈ", "oo" to "ഊ", "ai" to "ഐ", "au" to "ഔ",
        "ou" to "ഔ", "ae" to "ഏ", "oa" to "ഓ", "ru" to "ഋ",
        "a" to "അ", "i" to "ഇ", "u" to "ഉ", "e" to "എ", "o" to "ഒ"
    )

    private val vowelSigns = linkedMapOf(
        "aa" to "ാ", "ee" to "ീ", "oo" to "ൂ", "ai" to "ൈ", "au" to "ൗ",
        "ou" to "ൗ", "ae" to "േ", "oa" to "ോ", "ru" to "ൃ",
        "a" to "", "i" to "ി", "u" to "ു", "e" to "െ", "o" to "ൊ"
    )

    private val consonants = linkedMapOf(
        "ksh" to "ക്ഷ", "ng" to "ങ്ങ", "nj" to "ഞ്ഞ", "nd" to "ണ്ട",
        "nt" to "ന്റ", "nth" to "ന്ത", "tt" to "ട്ട", "pp" to "പ്പ",
        "kk" to "ക്ക", "ch" to "ച", "th" to "ത", "dh" to "ധ",
        "sh" to "ശ", "zh" to "ഴ", "ph" to "ഫ", "bh" to "ഭ",
        "kh" to "ഖ", "gh" to "ഘ", "jh" to "ഝ", "Th" to "ഠ",
        "Dh" to "ഢ", "Sh" to "ഷ",
        "k" to "ക", "g" to "ഗ", "c" to "ക", "j" to "ജ",
        "t" to "ട", "d" to "ഡ", "n" to "ന", "p" to "പ",
        "f" to "ഫ", "b" to "ബ", "m" to "മ", "y" to "യ",
        "r" to "ര", "l" to "ല", "v" to "വ", "w" to "വ",
        "s" to "സ", "h" to "ഹ", "L" to "ള", "R" to "റ", "N" to "ണ"
    )

    private val chilluMap = mapOf(
        "n" to "ൻ", "N" to "ൺ", "r" to "ർ", "l" to "ൽ", "L" to "ൾ", "k" to "ൿ"
    )

    private val commonWords = mapOf(
        "namaskaram" to "നമസ്കാരം",
        "malayalam" to "മലയാളം",
        "entha" to "എന്താ",
        "evide" to "എവിടെ",
        "sughamano" to "സുഖമാണോ",
        "nalla" to "നല്ല",
        "oru" to "ഒരു",
        "njan" to "ഞാൻ",
        "ningal" to "നിങ്ങൾ",
        "nanni" to "നന്ദി",
        "sheri" to "ശരി"
    )

    private const val VIRAMA = "്"

    fun transliterate(input: String): String {
        if (input.isEmpty()) return ""
        val lower = input.lowercase()
        commonWords[lower]?.let { return it }

        val result = StringBuilder()
        var i = 0
        val len = input.length

        while (i < len) {
            // Try matching a consonant first
            val consonantMatch = matchPrefix(input, i, consonants)
            if (consonantMatch != null) {
                val (engCons, malCons) = consonantMatch
                result.append(malCons)
                i += engCons.length

                // Check for following vowel sign
                val vowelMatch = matchPrefix(input, i, vowelSigns)
                if (vowelMatch != null) {
                    val (engVowel, malVowelSign) = vowelMatch
                    result.append(malVowelSign)
                    i += engVowel.length
                } else {
                    // Check for chillu at end of word or before consonant
                    if (i == len && chilluMap.containsKey(engCons)) {
                        result.deleteCharAt(result.length - 1)
                        result.append(chilluMap[engCons])
                    } else {
                        result.append(VIRAMA)
                    }
                }
                continue
            }

            // Try matching an independent vowel
            val indVowelMatch = matchPrefix(input, i, independentVowels)
            if (indVowelMatch != null) {
                val (engVowel, malVowel) = indVowelMatch
                result.append(malVowel)
                i += engVowel.length
                continue
            }

            // Keep unknown characters (numbers, punctuation, spaces) as-is
            result.append(input[i])
            i++
        }

        return result.toString()
    }

    private fun matchPrefix(text: String, index: Int, map: Map<String, String>): Pair<String, String>? {
        for ((key, value) in map) {
            if (text.startsWith(key, index, ignoreCase = false)) {
                return key to value
            }
            if (text.startsWith(key, index, ignoreCase = true)) {
                return key to value
            }
        }
        return null
    }
}
