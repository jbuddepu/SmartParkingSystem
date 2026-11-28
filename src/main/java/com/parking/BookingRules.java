package com.parking;

public class BookingRules {

    public static final int MAX_TEACHER_CAR_SLOTS = 5;
    public static final int MAX_STUDENT_BIKE_SLOTS = 20;

    public static int getMaxSlotsForRole(String role) {
        if ("Teacher".equalsIgnoreCase(role)) {
            return MAX_TEACHER_CAR_SLOTS;
        }
        return MAX_STUDENT_BIKE_SLOTS;
    }

    public static boolean canBookSlot(String role, int currentBookingsForLocation) {
        return currentBookingsForLocation < getMaxSlotsForRole(role);
    }

    public static boolean canUserBook(int activeUserBookings) {
        return activeUserBookings == 0;
    }

    public static boolean isEligibleLocationForRole(String role, String location) {
        if (role == null || location == null) return false;
        if ("Teacher".equalsIgnoreCase(role)) {
            return "ICT Back Side".equalsIgnoreCase(location);
        } else if ("Student".equalsIgnoreCase(role)) {
            return "Gitam Bhavan".equalsIgnoreCase(location) || "Mother Teresa Park".equalsIgnoreCase(location);
        }
        return false;
    }
}
