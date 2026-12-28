package com.smartparking.ui;

import com.smartparking.service.AccountService;
import com.smartparking.service.AdminService;
import com.smartparking.service.ReservationService;

/** The services the screens use. */
public record Services(AccountService accounts, ReservationService reservations, AdminService admin) { }
