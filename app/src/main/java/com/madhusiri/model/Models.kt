package com.madhusiri.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint

// ─── User ───────────────────────────────────────────────────────────────────

enum class UserRole { BEEKEEPER, FARMER }

data class User(
    @DocumentId val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.FARMER,
    val village: String = "",
    val fcmToken: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

// ─── Hive ────────────────────────────────────────────────────────────────────

enum class HiveStatus { HEALTHY, NEEDS_ATTENTION, CLOSED, INACTIVE }

data class Hive(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val location: GeoPoint = GeoPoint(0.0, 0.0),
    val village: String = "",
    val status: HiveStatus = HiveStatus.HEALTHY,
    val colonyCount: Int = 1,
    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

// ─── Spray Alert ─────────────────────────────────────────────────────────────

enum class AlertStatus { ACTIVE, EXPIRED, CANCELLED }
enum class PesticideType(val label: String, val isBeeSafe: Boolean) {
    UNKNOWN("Unknown", false),
    PYRETHROID("Pyrethroid", false),
    NEONICOTINOID("Neonicotinoid", false),
    ORGANOPHOSPHATE("Organophosphate", false),
    SPINOSAD("Spinosad (Bee-Safe)", true),
    KAOLIN_CLAY("Kaolin Clay (Bee-Safe)", true),
    NEEM_OIL("Neem Oil (Bee-Safe)", true),
    BIOLOGICAL("Biological Agent", true)
}

data class SprayAlert(
    @DocumentId val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val location: GeoPoint = GeoPoint(0.0, 0.0),
    val village: String = "",
    val pesticideType: PesticideType = PesticideType.UNKNOWN,
    val radiusKm: Double = 2.0,
    val scheduledAt: Timestamp = Timestamp.now(),
    val durationHours: Int = 4,
    val notes: String = "",
    val status: AlertStatus = AlertStatus.ACTIVE,
    val createdAt: Timestamp = Timestamp.now()
)

// ─── Hive Health Log ─────────────────────────────────────────────────────────

data class HiveHealthLog(
    @DocumentId val id: String = "",
    val hiveId: String = "",
    val ownerId: String = "",
    val date: Timestamp = Timestamp.now(),
    val queenSeen: Boolean = false,
    val honeyFrames: Int = 0,
    val broodFrames: Int = 0,
    val beePopulation: Int = 0, // estimated frames of bees
    val varroa: Boolean = false,
    val mood: String = "Calm", // Calm, Defensive, Aggressive
    val honeyHarvestedKg: Double = 0.0,
    val notes: String = ""
)

// ─── Bee-Safe Tips ───────────────────────────────────────────────────────────

data class BeeTip(
    val id: String,
    val title: String,
    val description: String,
    val category: TipCategory,
    val isSafe: Boolean
)

enum class TipCategory { PESTICIDE, TIMING, HABITAT, GENERAL }
