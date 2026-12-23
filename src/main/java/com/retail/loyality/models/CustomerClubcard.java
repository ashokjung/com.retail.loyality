package com.retail.loyality.models;

public record CustomerClubcard(
        long clubcardId,
        long primaryClubcardId,
        int clubcardType,
        int clubcardStatus) {
}
