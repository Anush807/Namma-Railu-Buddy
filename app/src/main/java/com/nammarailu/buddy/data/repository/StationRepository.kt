package com.nammarailu.buddy.data.repository

import com.nammarailu.buddy.data.model.*

/**
 * Provides sample data for Karnataka local train stations and trains.
 * In production, this would be fetched from an API.
 */
object StationRepository {

    val stations = listOf(
        Station("MYS", "Mysuru Junction", "MYS", 12.2958, 76.6394, "SWR", "Mysuru", 6),
        Station("SBC", "KSR Bengaluru City", "SBC", 12.9784, 77.5716, "SWR", "Bengaluru", 10),
        Station("MDA", "Mandya", "MDA", 12.5218, 76.8951, "SWR", "Mysuru", 3),
        Station("MDU", "Maddur", "MDU", 12.5847, 77.0441, "SWR", "Mysuru", 2),
        Station("CNA", "Channapatna", "CNA", 12.6513, 77.2066, "SWR", "Mysuru", 2),
        Station("RRB", "Ramanagaram", "RRB", 12.7269, 77.2806, "SWR", "Mysuru", 2),
        Station("BWT", "Bidadi", "BWT", 12.7972, 77.3894, "SWR", "Bengaluru", 2),
        Station("KGI", "Kengeri", "KGI", 12.9034, 77.4841, "SWR", "Bengaluru", 3),
        Station("YNK", "Yeshwantpur", "YNK", 13.0281, 77.5344, "SWR", "Bengaluru", 6),
        Station("BNC", "Bengaluru Cantonment", "BNC", 12.9998, 77.5987, "SWR", "Bengaluru", 4),
        Station("BAND", "Banaswadi", "BAND", 13.0117, 77.6458, "SWR", "Bengaluru", 2),
        Station("HAS", "Hassan", "HAS", 13.0072, 76.0961, "SWR", "Mysuru", 4),
        Station("ASK", "Arsikere Junction", "ASK", 13.3142, 76.2609, "SWR", "Mysuru", 4),
        Station("BRU", "Birur Junction", "BRU", 13.5974, 75.9715, "SWR", "Mysuru", 3),
        Station("DVG", "Davangere", "DVG", 14.4664, 75.9218, "SWR", "Hubli", 3),
        Station("HBL", "Hubli Junction", "HBL", 15.3540, 75.1247, "SWR", "Hubli", 5),
        Station("UBL", "Dharwad", "UBL", 15.4649, 75.0078, "SWR", "Hubli", 2),
        Station("TK", "Tumkur", "TK", 13.3379, 77.1010, "SWR", "Bengaluru", 3),
        Station("SKLR", "Shravanabelagola", "SKLR", 12.8592, 76.4879, "SWR", "Mysuru", 1),
        Station("PNE", "Pandavapura", "PNE", 12.4875, 76.6660, "SWR", "Mysuru", 2),
        Station("WFD", "Whitefield", "WFD", 12.9921, 77.7560, "SWR", "Bengaluru", 3),
        Station("KJM", "Krishnarajapuram", "KJM", 12.9980, 77.6971, "SWR", "Bengaluru", 3),
        Station("HSRA", "Hosur", "HSRA", 12.7409, 77.8253, "SWR", "Bengaluru", 2),
        Station("BNCE", "Baiyyappanahalli", "BNCE", 12.9925, 77.6660, "SWR", "Bengaluru", 3),
        Station("SHM", "Shivamogga Town", "SHM", 13.9299, 75.5681, "SWR", "Mysuru", 3)
    )

    val sampleTrains = listOf(
        Train(
            id = "56201",
            number = "56201",
            name = "MYS-SBC Passenger",
            departureTime = "05:30",
            arrivalTime = "09:45",
            fromStation = "MYS",
            toStation = "SBC",
            trainType = TrainType.PASSENGER,
            coachLayout = getPassengerCoachLayout(),
            status = TrainStatus.ON_TIME
        ),
        Train(
            id = "56202",
            number = "56202",
            name = "SBC-MYS Passenger",
            departureTime = "16:00",
            arrivalTime = "20:15",
            fromStation = "SBC",
            toStation = "MYS",
            trainType = TrainType.PASSENGER,
            coachLayout = getPassengerCoachLayout(),
            status = TrainStatus.ON_TIME
        ),
        Train(
            id = "66523",
            number = "66523",
            name = "YNK-MYS MEMU",
            departureTime = "06:45",
            arrivalTime = "10:30",
            fromStation = "YNK",
            toStation = "MYS",
            trainType = TrainType.MEMU,
            coachLayout = getMemuCoachLayout(),
            status = TrainStatus.ON_TIME
        ),
        Train(
            id = "66524",
            number = "66524",
            name = "MYS-YNK MEMU",
            departureTime = "14:30",
            arrivalTime = "18:15",
            fromStation = "MYS",
            toStation = "YNK",
            trainType = TrainType.MEMU,
            coachLayout = getMemuCoachLayout(),
            status = TrainStatus.DELAYED
        ),
        Train(
            id = "56213",
            number = "56213",
            name = "SBC-ASK Passenger",
            departureTime = "07:00",
            arrivalTime = "13:30",
            fromStation = "SBC",
            toStation = "ASK",
            trainType = TrainType.PASSENGER,
            coachLayout = getPassengerCoachLayout(),
            status = TrainStatus.ON_TIME
        ),
        Train(
            id = "56277",
            number = "56277",
            name = "SBC-TK DEMU",
            departureTime = "08:15",
            arrivalTime = "10:45",
            fromStation = "SBC",
            toStation = "TK",
            trainType = TrainType.DEMU,
            coachLayout = getDemuCoachLayout(),
            status = TrainStatus.ON_TIME
        ),
        Train(
            id = "56215",
            number = "56215",
            name = "SBC-SHM Passenger",
            departureTime = "09:30",
            arrivalTime = "16:45",
            fromStation = "SBC",
            toStation = "SHM",
            trainType = TrainType.PASSENGER,
            coachLayout = getPassengerCoachLayout(),
            status = TrainStatus.ON_TIME
        ),
        Train(
            id = "66539",
            number = "66539",
            name = "SBC-HSRA MEMU",
            departureTime = "17:45",
            arrivalTime = "19:30",
            fromStation = "SBC",
            toStation = "HSRA",
            trainType = TrainType.MEMU,
            coachLayout = getMemuCoachLayout(),
            status = TrainStatus.ON_TIME
        )
    )

    fun getTrainsForStation(stationId: String): List<Train> {
        return sampleTrains.filter { train ->
            train.fromStation == stationId || train.toStation == stationId ||
                    stations.any { station ->
                        station.id == stationId &&
                                isStationOnRoute(station, train)
                    }
        }
    }

    private fun isStationOnRoute(station: Station, train: Train): Boolean {
        // Simplified route definitions
        val mysSbcRoute = listOf("MYS", "PNE", "MDA", "MDU", "CNA", "RRB", "BWT", "KGI", "SBC")
        val sbcYnkRoute = listOf("SBC", "BNC", "BAND", "KJM", "BNCE", "YNK")
        val sbcAskRoute = listOf("SBC", "TK", "ASK", "BRU")
        val sbcHsraRoute = listOf("SBC", "KJM", "HSRA")
        val sbcTkRoute = listOf("SBC", "TK")
        val sbcShmRoute = listOf("SBC", "TK", "ASK", "BRU", "SHM")

        if (train.fromStation == "MYS" || train.toStation == "MYS") {
            if (train.fromStation == "YNK" || train.toStation == "YNK") {
                return station.id in (mysSbcRoute + sbcYnkRoute)
            }
            return station.id in mysSbcRoute
        }
        if (train.fromStation == "YNK" || train.toStation == "YNK") {
            return station.id in sbcYnkRoute
        }
        if (train.toStation == "ASK" || train.fromStation == "ASK") {
            return station.id in sbcAskRoute
        }
        if (train.toStation == "HSRA" || train.fromStation == "HSRA") {
            return station.id in sbcHsraRoute
        }
        if (train.toStation == "TK" || train.fromStation == "TK") {
            return station.id in sbcTkRoute
        }
        if (train.toStation == "SHM" || train.fromStation == "SHM") {
            return station.id in sbcShmRoute
        }
        return false
    }

    fun getStationById(id: String): Station? = stations.find { it.id == id }

    fun searchStations(query: String): List<Station> {
        if (query.isBlank()) return stations
        val lowered = query.lowercase()
        return stations.filter {
            it.name.lowercase().contains(lowered) ||
                    it.code.lowercase().contains(lowered)
        }
    }

    private fun getPassengerCoachLayout(): List<Coach> = listOf(
        Coach("LOCO", CoachType.ENGINE, 1),
        Coach("GEN-1", CoachType.GENERAL, 2),
        Coach("GEN-2", CoachType.GENERAL, 3),
        Coach("LADIES", CoachType.LADIES, 4),
        Coach("GEN-3", CoachType.GENERAL, 5),
        Coach("GEN-4", CoachType.GENERAL, 6),
        Coach("RES-1", CoachType.RESERVED, 7),
        Coach("GEN-5", CoachType.GENERAL, 8),
        Coach("SLR", CoachType.LUGGAGE, 9)
    )

    private fun getMemuCoachLayout(): List<Coach> = listOf(
        Coach("MC-1", CoachType.ENGINE, 1),
        Coach("TC-1", CoachType.GENERAL, 2),
        Coach("TC-2", CoachType.GENERAL, 3),
        Coach("LADIES", CoachType.LADIES, 4),
        Coach("TC-3", CoachType.GENERAL, 5),
        Coach("TC-4", CoachType.GENERAL, 6),
        Coach("DTC", CoachType.ENGINE, 7)
    )

    private fun getDemuCoachLayout(): List<Coach> = listOf(
        Coach("DPC", CoachType.ENGINE, 1),
        Coach("TC-1", CoachType.GENERAL, 2),
        Coach("LADIES", CoachType.LADIES, 3),
        Coach("TC-2", CoachType.GENERAL, 4),
        Coach("NDPC", CoachType.ENGINE, 5)
    )
}
