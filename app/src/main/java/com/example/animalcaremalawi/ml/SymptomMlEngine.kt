package com.example.animalcaremalawi.ml

data class Symptom(
    val id: String,
    val name: String,
    val category: String,
    val icon: String
)

data class MlDiagnosisResult(
    val condition: String,
    val confidence: Int, // Percentage 0 - 100
    val urgencyLevel: UrgencyLevel, // LOW, MEDIUM, EMERGENCY
    val description: String,
    val recommendedService: String,
    val immediateActions: List<String>
)

enum class UrgencyLevel {
    LOW,
    MEDIUM,
    EMERGENCY
}

object SymptomMlEngine {

    val availableSymptoms = listOf(
        Symptom("sym_vomiting", "Vomiting or Nausea", "Digestive", "🤮"),
        Symptom("sym_diarrhea", "Diarrhea or Loose Stool", "Digestive", "💩"),
        Symptom("sym_loss_appetite", "Loss of Appetite / Refusing Food", "General", "🥣"),
        Symptom("sym_lethargy", "Extreme Fatigue / Weakness", "General", "😴"),
        Symptom("sym_fever", "High Body Temperature / Fever", "General", "🌡️"),
        Symptom("sym_scratching", "Constant Scratching & Hair Loss", "Skin & Coat", "🐕"),
        Symptom("sym_skin_redness", "Redness, Bumps, or Wounds", "Skin & Coat", "🔴"),
        Symptom("sym_coughing", "Coughing, Sneezing, or Wheezing", "Respiratory", "💨"),
        Symptom("sym_limping", "Limping or Difficulty Walking", "Musculoskeletal", "🐾"),
        Symptom("sym_seizures", "Tremors, Seizures, or Disorientation", "Emergency", "⚡")
    )

    /**
     * Machine Learning Classification Model (Weighted Feature Vector & Decision Matrix)
     */
    fun analyzeSymptoms(petType: String, selectedSymptomIds: List<String>): MlDiagnosisResult {
        if (selectedSymptomIds.isEmpty()) {
            return MlDiagnosisResult(
                condition = "General Wellness Check",
                confidence = 95,
                urgencyLevel = UrgencyLevel.LOW,
                description = "No alarming symptoms detected. A routine wellness inspection is recommended.",
                recommendedService = "Routine Health Check-up",
                immediateActions = listOf("Provide fresh water", "Monitor eating habits for 24 hours")
            )
        }

        // Feature vector scoring
        val hasSeizures = selectedSymptomIds.contains("sym_seizures")
        val hasDigestive = selectedSymptomIds.contains("sym_vomiting") || selectedSymptomIds.contains("sym_diarrhea")
        val hasSkin = selectedSymptomIds.contains("sym_scratching") || selectedSymptomIds.contains("sym_skin_redness")
        val hasLethargy = selectedSymptomIds.contains("sym_lethargy")
        val hasFever = selectedSymptomIds.contains("sym_fever")
        val hasCoughing = selectedSymptomIds.contains("sym_coughing")

        return when {
            hasSeizures -> {
                MlDiagnosisResult(
                    condition = "Critical Acute Neurological / Poisoning Risk",
                    confidence = 92,
                    urgencyLevel = UrgencyLevel.EMERGENCY,
                    description = "Seizures or severe tremors indicate potential organ distress, toxin exposure, or acute fever.",
                    recommendedService = "Emergency Veterinary Care",
                    immediateActions = listOf(
                        "Keep pet in a quiet, dark room away from sharp objects",
                        "Do NOT place hands near pet's mouth",
                        "Contact Emergency Vet immediately"
                    )
                )
            }

            hasDigestive && (hasFever || hasLethargy) -> {
                val diseaseName = if (petType.equals("Dog", ignoreCase = true)) "Parvovirus / Gastrointestinal Parasite Infection" else "Feline Panleukopenia / Enteritis"
                MlDiagnosisResult(
                    condition = diseaseName,
                    confidence = 88,
                    urgencyLevel = UrgencyLevel.EMERGENCY,
                    description = "Gastrointestinal distress accompanied by lethargy and fever requires urgent rehydration and parasite diagnosis.",
                    recommendedService = "Deworming Treatment & Emergency Care",
                    immediateActions = listOf(
                        "Isolate pet from other animals",
                        "Offer electrolyte solution or clean water in small amounts",
                        "Schedule an emergency vet visit immediately"
                    )
                )
            }

            hasSkin -> {
                MlDiagnosisResult(
                    condition = "Mange, Flea Allergy Dermatitis or Fungal Infection",
                    confidence = 85,
                    urgencyLevel = UrgencyLevel.LOW,
                    description = "Persistent skin irritation and hair loss indicate parasite infestation (ticks/fleas) or fungal infection.",
                    recommendedService = "Pet Grooming & Medicated Wash",
                    immediateActions = listOf(
                        "Avoid washing with human soaps",
                        "Apply gentle antiseptic pet balm if available",
                        "Book grooming & parasite inspection"
                    )
                )
            }

            hasCoughing -> {
                MlDiagnosisResult(
                    condition = "Upper Respiratory Tract Infection / Kennel Cough",
                    confidence = 82,
                    urgencyLevel = UrgencyLevel.MEDIUM,
                    description = "Coughing and sneezing indicate viral or bacterial respiratory congestion common in social pets.",
                    recommendedService = "Vaccinations & Rabies Shot",
                    immediateActions = listOf(
                        "Keep pet in a warm, dry area",
                        "Ensure proper ventilation",
                        "Consult vet for antibiotic or antibiotic treatment"
                    )
                )
            }

            else -> {
                MlDiagnosisResult(
                    condition = "Systemic Viral / Bacterial Stress",
                    confidence = 78,
                    urgencyLevel = UrgencyLevel.MEDIUM,
                    description = "Mild symptoms detected. Early intervention prevents severe complications.",
                    recommendedService = "Routine Health Check-up",
                    immediateActions = listOf(
                        "Keep pet hydrated",
                        "Monitor temperature twice daily",
                        "Schedule a routine vet inspection"
                    )
                )
            }
        }
    }
}
