package com.vidhya.seatreserve.data.seed

import com.vidhya.seatreserve.domain.model.PricingPlan
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.SeatSection
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenter

object ChandraLayoutSeed {

    fun createSeatsForCenter(centerId: String, totalSeats: Int): List<Seat> {
        val count = totalSeats.coerceIn(12, 80)
        return (1..count).map { index ->
            val section = when {
                index <= (count * 0.42).toInt() -> SeatSection.SILENT_ZONE_A
                index <= (count * 0.84).toInt() -> SeatSection.SILENT_ZONE_B
                else -> SeatSection.WINDOW_ROW
            }
            // Mark a realistic ~20% occupied by walk-ins initially
            val status = if (index % 5 == 0) SeatStatus.OCCUPIED_WALKIN else SeatStatus.AVAILABLE
            Seat(
                id = "$centerId-S-$index",
                numberLabel = index.toString().padStart(2, '0'),
                section = section,
                status = status
            )
        }
    }

    fun initialStudyCenters(): List<StudyCenter> = listOf(
        StudyCenter(
            id = "cl-1",
            name = "THE BEST STUDY CENTRE",
            category = "Education center",
            rating = 5.0,
            reviewCount = 87,
            address = "No 7, SS Complex, 80 Feet Rd, 2nd Phase, Chandra Layout, Bengaluru 560040",
            phone = "088675 63067",
            openHours = "Open 24 hours",
            highlightQuote = "Clean and well-ventilated study space at such a pocket-friendly cost.",
            directionsUrl = "https://www.google.com/maps/dir//No+7,+THE+BEST+STUDY+CENTRE,+ss+complex,+80+Feet+Rd,+2nd+Phase,+Chandralayout,+Bengaluru,+Karnataka+560040",
            totalSeats = 45,
            pricing = PricingPlan(80, 450, 1500, 15000),
            seats = createSeatsForCenter("cl-1", 45)
        ),
        StudyCenter(
            id = "cl-2",
            name = "Gyan Study Center",
            category = "Studying center",
            rating = 4.7,
            reviewCount = 152,
            address = "3rd Floor, M.V.R Plaza, 12, above Agrifarm Supermarket, 2nd Cross Rd, opp. Basaveshwara Layout Public Park, Chandra Layout",
            phone = "080502 01796",
            openHours = "Open 24 hours",
            highlightQuote = "Clean premise, study friendly, perfect light and study atmosphere",
            directionsUrl = "https://www.google.com/maps/dir//3rd+floor,+Gyan+Study+Center,+M.V.R+plaza,+12,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 60,
            pricing = PricingPlan(99, 550, 1800, 18000),
            seats = createSeatsForCenter("cl-2", 60)
        ),
        StudyCenter(
            id = "cl-3",
            name = "Pragathi Study Centre",
            category = "Studying center",
            rating = 4.6,
            reviewCount = 41,
            address = "59, 80 Feet Rd, 2nd Main, Jyothi Nagar, Chandra Layout, Bengaluru 560072",
            phone = "Not listed",
            openHours = "Open 24 hours",
            highlightQuote = "Good study centre with peaceful environment and well maintained.",
            directionsUrl = "https://www.google.com/maps/dir//Pragathi+Study+Centre,+59,+80+Feet+Rd,+Chandra+Layout,+Bengaluru,+Karnataka+560072",
            totalSeats = 40,
            pricing = PricingPlan(85, 480, 1600, 16500),
            seats = createSeatsForCenter("cl-3", 40)
        ),
        StudyCenter(
            id = "cl-4",
            name = "VR4U STUDY CENTRE",
            category = "Studying center",
            rating = 4.8,
            reviewCount = 95,
            address = "No. 1234, 1st Floor, 8th Cross Road, 4th Main Rd, Chandra Layout, Bengaluru 560040",
            phone = "070112 00723",
            openHours = "Open 24 hours",
            highlightQuote = "Focused study desks with silent ambience for competitive exam aspirants.",
            directionsUrl = "https://www.google.com/maps/dir//VR4U+STUDY+CENTRE,+no.1234+,1st+floor,+8th+Cross+Road,+4th+Main+Rd,+Bengaluru,+Karnataka+560040",
            totalSeats = 50,
            pricing = PricingPlan(90, 500, 1700, 17500),
            seats = createSeatsForCenter("cl-4", 50)
        ),
        StudyCenter(
            id = "cl-5",
            name = "Spardha Arivu Study Center",
            category = "Education center",
            rating = 4.8,
            reviewCount = 98,
            address = "Chandra Layout Main Rd, Widia Layout, Vijayanagar, Bengaluru 560040",
            phone = "063059 41628",
            openHours = "Open · Closes 11 PM",
            highlightQuote = "An amazing study space. Good environment and atmosphere.",
            directionsUrl = "https://www.google.com/maps/dir//Spardha+Arivu+Study+Center,+Chandra+Layout+Main+Rd,+Vijayanagar,+Bengaluru,+Karnataka+560040",
            totalSeats = 48,
            pricing = PricingPlan(90, 520, 1750, 17800),
            seats = createSeatsForCenter("cl-5", 48)
        ),
        StudyCenter(
            id = "cl-6",
            name = "SVM STUDY CENTRE",
            category = "Studying center",
            rating = 4.6,
            reviewCount = 93,
            address = "1220, P.H. Tower, 80 Feet Road, 1st Stage, 2nd Phase, Chandra Layout, Vijayanagar, Bengaluru 560040",
            phone = "063660 32757",
            openHours = "Open 6 AM - 11 PM",
            highlightQuote = "Environment is very nice to study and the learning ability increases",
            directionsUrl = "https://www.google.com/maps/dir//SVM+STUDY+CENTRE,+1220,+P.H.+Tower,+80+Feet+Road,+Bengaluru,+Karnataka+560040",
            totalSeats = 55,
            pricing = PricingPlan(95, 530, 1800, 18200),
            seats = createSeatsForCenter("cl-6", 55)
        ),
        StudyCenter(
            id = "cl-7",
            name = "Quest Study Centre",
            category = "Library",
            rating = 4.9,
            reviewCount = 36,
            address = "XG6H+638, Basaveshwara HBCS Layout 2nd Stage, Chandra Layout, Bengaluru 560040",
            phone = "Not listed",
            openHours = "Open 24 hours",
            highlightQuote = "Good study centre... Neatly maintained... Polite owner.",
            directionsUrl = "https://www.google.com/maps/dir//XG6H%2B638+Quest+Study+Centre,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 38,
            pricing = PricingPlan(85, 490, 1650, 16800),
            seats = createSeatsForCenter("cl-7", 38)
        ),
        StudyCenter(
            id = "cl-8",
            name = "S S STUDY CENTRE",
            category = "Library",
            rating = 4.6,
            reviewCount = 76,
            address = "2nd Floor, No 106, 1st Main Rd, opp. Polar Bear, Chandra Layout, Bengaluru 560040",
            phone = "096636 89354",
            openHours = "Open 24 hours",
            highlightQuote = "Good study hall with minimum disturbance compared to others...",
            directionsUrl = "https://www.google.com/maps/dir//2nd+Floor,+S+S+STUDY+CENTRE,+No+106,+1st+Main+Rd,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 42,
            pricing = PricingPlan(90, 500, 1700, 17200),
            seats = createSeatsForCenter("cl-8", 42)
        ),
        StudyCenter(
            id = "cl-9",
            name = "Akshara Study Centre",
            category = "Library",
            rating = 4.5,
            reviewCount = 51,
            address = "Ground Floor, 4, 4th Main Rd, Dwaraka Nagar, Chandra Layout, Bengaluru 560072",
            phone = "086602 52001",
            openHours = "Open · Closes 11:55 PM",
            highlightQuote = "AC is there then it is completely a silent and peaceful place to study",
            directionsUrl = "https://www.google.com/maps/dir//Ground+Floor,+Akshara+Study+Centre,+4,+4th+Main+Rd,+Chandra+Layout,+Bengaluru,+Karnataka+560072",
            totalSeats = 44,
            pricing = PricingPlan(100, 580, 1950, 19500),
            seats = createSeatsForCenter("cl-9", 44)
        ),
        StudyCenter(
            id = "cl-10",
            name = "Veda Study Centre",
            category = "Education center",
            rating = 5.0,
            reviewCount = 13,
            address = "4th Floor, 96, Chandra Layout Main Rd, above KFC, next to HP Petrol Pump, Maruthi Nagar, Bengaluru 560040",
            phone = "Not listed",
            openHours = "Open 24 hours",
            highlightQuote = "Spacious and friendly environment for study.",
            directionsUrl = "https://www.google.com/maps/dir//4th+Floor,+Veda+Study+Centre,+96,+Chandra+Layout+Main+Rd,+Bengaluru,+Karnataka+560040",
            totalSeats = 52,
            pricing = PricingPlan(95, 540, 1850, 18500),
            seats = createSeatsForCenter("cl-10", 52)
        ),
        StudyCenter(
            id = "cl-11",
            name = "Yashaswini Study Centre",
            category = "Library",
            rating = 4.9,
            reviewCount = 27,
            address = "101/A, Chandra Layout Main Rd, opp. DryFruits Shop, Widia Layout, Bengaluru 560040",
            phone = "091084 58599",
            openHours = "Open · Closes 11:30 PM",
            highlightQuote = "It's a great place for productive and cost-effective learning.",
            directionsUrl = "https://www.google.com/maps/dir//Yashaswini+Study+Centre,+101%2FA,+Chandra+Layout+Main+Rd,+Bengaluru,+Karnataka+560040",
            totalSeats = 36,
            pricing = PricingPlan(80, 450, 1550, 15500),
            seats = createSeatsForCenter("cl-11", 36)
        ),
        StudyCenter(
            id = "cl-12",
            name = "Pavan Study Centre",
            category = "Studying center",
            rating = 4.4,
            reviewCount = 118,
            address = "1234, 8th Cross Rd, Gangondanahalli, Nagarbhavi 1st Stage, 2nd Phase, Bengaluru 560040",
            phone = "093412 20067",
            openHours = "Open 24 hours",
            highlightQuote = "Reliable 24/7 reading hall for long exam preparation hours.",
            directionsUrl = "https://www.google.com/maps/dir//Pavan+Study+Centre,+1234,+8th+Cross+Rd,+Karnataka+560040",
            totalSeats = 58,
            pricing = PricingPlan(85, 475, 1600, 16000),
            seats = createSeatsForCenter("cl-12", 58)
        ),
        StudyCenter(
            id = "cl-13",
            name = "Sri KalaBhairaveshwara StudyCentre",
            category = "Study Hall",
            rating = 4.7,
            reviewCount = 166,
            address = "1233A, 1st & 2nd Floor, Opp. ICICI Bank, 80 Feet Road, Bus Depot Rd, Chandra Layout, Bengaluru 560040",
            phone = "098450 35152",
            openHours = "Open 24 hours",
            highlightQuote = "Good spacious and better infra with cleanliness.",
            directionsUrl = "https://www.google.com/maps/dir//Sri+KalaBhairaveshwara+StudyCentre,+1233A,+80feet+Road,+Bengaluru,+Karnataka+560040",
            totalSeats = 70,
            pricing = PricingPlan(100, 600, 2000, 20000),
            seats = createSeatsForCenter("cl-13", 70)
        ),
        StudyCenter(
            id = "cl-14",
            name = "Vishisht Study Space",
            category = "Library",
            rating = 4.9,
            reviewCount = 20,
            address = "4, Basaveshwara HBCS Layout 2nd Stage, Chandra Layout, Attiguppe, Bengaluru 560040",
            phone = "096069 87980",
            openHours = "Open 24 hours",
            highlightQuote = "I really love this study space.",
            directionsUrl = "https://www.google.com/maps/dir//Vishisht+Study+Space,+4,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 34,
            pricing = PricingPlan(90, 510, 1750, 17500),
            seats = createSeatsForCenter("cl-14", 34)
        ),
        StudyCenter(
            id = "cl-15",
            name = "Intellize study centre",
            category = "Studying center",
            rating = 4.8,
            reviewCount = 20,
            address = "3, 80 Feet Rd, Nagarbhavi 1st Stage, Chandra Layout, Bengaluru 560040",
            phone = "094484 41850",
            openHours = "Open 24 hours",
            highlightQuote = "Good ambience and silent place to study for the competitive exams.",
            directionsUrl = "https://www.google.com/maps/dir//Intellize+study+centre,+3,+80+Feet+Rd,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 46,
            pricing = PricingPlan(95, 550, 1850, 18500),
            seats = createSeatsForCenter("cl-15", 46)
        ),
        StudyCenter(
            id = "cl-16",
            name = "Spoorthi study centre",
            category = "Studying center",
            rating = 4.7,
            reviewCount = 14,
            address = "85, 8th Cross Rd, Chandra Layout, KPA Block, Bengaluru 560040",
            phone = "Not listed",
            openHours = "Open 24 hours",
            highlightQuote = "Calm reading room near 8th Cross Road.",
            directionsUrl = "https://www.google.com/maps/dir//Spoorthi+study+centre,+85,+8th+Cross+Rd,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 32,
            pricing = PricingPlan(80, 440, 1500, 15000),
            seats = createSeatsForCenter("cl-16", 32)
        ),
        StudyCenter(
            id = "cl-17",
            name = "Vistaraa Study Centre",
            category = "Library",
            rating = 4.5,
            reviewCount = 49,
            address = "2nd Floor, 1234/A, 1st Cross Rd, above IDFC Bank, 2nd Block, Nagarbhavi 1st Stage, Chandra Layout 560040",
            phone = "070195 71961",
            openHours = "Open 24 hours",
            highlightQuote = "Vistara is one of the well maintained study centers for serious aspirants.",
            directionsUrl = "https://www.google.com/maps/dir//2nd+Floor,+Vistaraa+Study+Centre,+1234%2FA,+1st+Cross+Rd,+Bengaluru,+Karnataka+560040",
            totalSeats = 50,
            pricing = PricingPlan(95, 540, 1800, 18000),
            seats = createSeatsForCenter("cl-17", 50)
        ),
        StudyCenter(
            id = "cl-18",
            name = "MARGADARSHI STUDY CENTRE",
            category = "Education center",
            rating = 4.3,
            reviewCount = 20,
            address = "Opposite to Devi Upahar, Chandra Layout, Bengaluru 560040",
            phone = "Not listed",
            openHours = "Open 24 hours",
            highlightQuote = "Peacefull Study environment",
            directionsUrl = "https://www.google.com/maps/dir//MARGADARSHI+STUDY+CENTRE,+opposite+to+Devi+upahar,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 38,
            pricing = PricingPlan(75, 420, 1450, 14500),
            seats = createSeatsForCenter("cl-18", 38)
        ),
        StudyCenter(
            id = "cl-19",
            name = "Shree Vidyanikethan Study Centre",
            category = "Library",
            rating = 4.5,
            reviewCount = 12,
            address = "8th Cross, Widia Layout, Chandra Layout, KPA Block, Vijayanagar, Bengaluru 560040",
            phone = "078927 30296",
            openHours = "Open 24 hours",
            highlightQuote = "Good n hygienic lib, extra reference books available.",
            directionsUrl = "https://www.google.com/maps/dir//Shree+Vidyanikethan+Study+Centre,+8th+cross,+widia+layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 40,
            pricing = PricingPlan(85, 480, 1600, 16000),
            seats = createSeatsForCenter("cl-19", 40)
        ),
        StudyCenter(
            id = "cl-20",
            name = "AIM STUDY CENTER",
            category = "Studying center",
            rating = 4.8,
            reviewCount = 20,
            address = "Near Bus Depot Rd, beside Davanagere Bennedose, Chandra Layout, Bengaluru 560040",
            phone = "083101 19923",
            openHours = "Open 24 hours",
            highlightQuote = "Good study environment, big cubicles, affordable price",
            directionsUrl = "https://www.google.com/maps/dir//AIM+STUDY+CENTER,+Near,+Bus+Depot+Rd,+Chandra+Layout,+Bengaluru,+Karnataka+560040",
            totalSeats = 48,
            pricing = PricingPlan(85, 490, 1650, 16500),
            seats = createSeatsForCenter("cl-20", 48)
        )
    )
}
