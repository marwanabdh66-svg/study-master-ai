package com.studymaster.ai.learning

object ChemistryLabCalculations {
    fun amountOfSubstance(massGrams: Double, molarMassGramsPerMol: Double): Double {
        require(massGrams > 0 && massGrams.isFinite()) { "mass must be positive" }
        require(molarMassGramsPerMol > 0 && molarMassGramsPerMol.isFinite()) {
            "molar mass must be positive"
        }
        return massGrams / molarMassGramsPerMol
    }

    fun molarConcentration(moles: Double, volumeLiters: Double): Double {
        require(moles >= 0 && moles.isFinite()) { "amount must be non-negative" }
        require(volumeLiters > 0 && volumeLiters.isFinite()) { "volume must be positive" }
        return moles / volumeLiters
    }
}

data class GeneticsCrossResult(
    val offspringGenotypes: List<String>,
    val genotypeCounts: Map<String, Int>
)

object GeneticsLabEngine {
    /** Creates the four equally likely allele combinations for a single-gene cross. */
    fun cross(parentOne: String, parentTwo: String): GeneticsCrossResult {
        require(isValidPair(parentOne) && isValidPair(parentTwo)) {
            "each parent must have two alleles of the same gene"
        }
        val offspring = listOf(
            "" + parentOne[0] + parentTwo[0],
            "" + parentOne[0] + parentTwo[1],
            "" + parentOne[1] + parentTwo[0],
            "" + parentOne[1] + parentTwo[1]
        ).map { genotype -> genotype.toList().sortedByDescending { it.isUpperCase() }.joinToString("") }
        return GeneticsCrossResult(
            offspringGenotypes = offspring,
            genotypeCounts = offspring.groupingBy { it }.eachCount()
        )
    }

    private fun isValidPair(pair: String): Boolean =
        pair.length == 2 && pair.all { it.isLetter() } &&
            pair[0].equals(pair[1], ignoreCase = true)
}
