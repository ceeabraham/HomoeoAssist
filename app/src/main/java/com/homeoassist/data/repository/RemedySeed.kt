package com.homeoassist.data.repository

import com.homeoassist.data.entity.RemedyEntity

object RemedySeed {
    val items = listOf(
        RemedyEntity(name = "Sulphur", aliases = "S", keyNotes = "Itching, burning and heat; traditional keynotes include restlessness and worse from heat."),
        RemedyEntity(name = "Nat Mur", aliases = "Natr M", keyNotes = "Tearful and reserved; traditional keynotes include grief and salt craving."),
        RemedyEntity(name = "Pulsatilla", aliases = "Puls", keyNotes = "Changeable symptoms; traditional keynotes include weepiness and desire for consolation."),
        RemedyEntity(name = "Lycopodium", aliases = "Lyc", keyNotes = "Right-sided complaints; traditional keynotes include digestion and worse in the afternoon."),
        RemedyEntity(name = "Calc Fluor", aliases = "Calc F", keyNotes = "Traditional keynotes include loss of elasticity and joint or dental complaints."),
        RemedyEntity(name = "Calc Carbonicum", aliases = "Calc C", keyNotes = "Traditional keynotes include sensitivity to cold and susceptibility to colds."),
        RemedyEntity(name = "Nux Vomica", aliases = "Nux v", keyNotes = "Traditional keynotes include irritability and digestive complaints after rich food or stimulants."),
        RemedyEntity(name = "Belladonna", aliases = "Bell", keyNotes = "Traditional keynotes include sudden high fever and throbbing pain."),
        RemedyEntity(name = "Bryonia", aliases = "Bry", keyNotes = "Traditional keynotes include worse from motion and desire for rest."),
        RemedyEntity(name = "Rhus Tox", aliases = "Rhus t", keyNotes = "Traditional keynotes include better from gentle motion and worse from rest."),
        RemedyEntity(name = "Arnica", aliases = "Arn", keyNotes = "Traditional keynotes include bruising and soreness as after a fall."),
        RemedyEntity(name = "Calendula", aliases = "Cal", remedyType = "External Application", keyNotes = "External application reference; verify concentration and use with a qualified practitioner."),
        RemedyEntity(name = "Kali Sulph", aliases = "Kali S", remedyType = "Biochemic", keyNotes = "Biochemic reference; verify potency and use with a qualified practitioner."),
        RemedyEntity(name = "Nat Phos", aliases = "Nat P", remedyType = "Biochemic", keyNotes = "Biochemic reference; verify potency and use with a qualified practitioner."),
        RemedyEntity(name = "Medorrhinum", aliases = "Med", remedyType = "Nosode", keyNotes = "Nosode reference; use only under qualified homeopathic supervision.")
    )
}
