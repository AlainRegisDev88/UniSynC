# UniSynC Sample Data

Enter the records in this order: clubs, members, memberships, venues, events, then registrations and expenses.
For a quick automatic demo instead, choose **5. Run Demo Journey** from the main menu.

## Clubs
| ID | Name | Description |
|---|---|---|
| C001 | Robotics Club | Designs, builds and programs robots, and enters robotics competitions |
| C002 | Google Developer Club | A Google Developer Group chapter at Ashesi that runs workshops on Google technologies |
| C003 | Claude Developer Club | A student club, supported by Anthropic, for building projects with Claude |
| C004 | Media Club | Publishes campus news, runs the school website and covers events through photography |

## Members
| ID | Name | Email | Role |
|---|---|---|---|
| M001 | Nana | nana@gmail.com | President |
| M002 | Eric | eric@gmail.com | Member |
| M003 | John | john@gmail.com | Member |
| M004 | Emmanuel | emmanuel@gmail.com | Treasurer |
| M005 | Kwame | kwame@gmail.com | Member |

## Memberships
| Club | Members |
|---|---|
| C001 Robotics Club | Nana, Eric, Kwame |
| C002 Google Developer Club | John, Emmanuel, Kwame |
| C003 Claude Developer Club | Eric, Kwame |
| C004 Media Club | Nana, John |

## Venues
| ID | Name | Capacity |
|---|---|---|
| V001 | The Hive | 100 |
| V002 | RB 115 | 75 |
| V003 | RB 100 | 50 |
| V004 | Databank 218 | 50 |

## Events
| ID | Type | Name | Date | Capacity | Club | Venue | Budget | Type-specific values |
|---|---|---|---|---|---|---|---|---|
| E001 | Workshop | Intro to Arduino | 2026-12-15 | 30 | C001 | V002 RB 115 | 800.00 | Facilitator: Kofi Asante, fee 300.00, materials 20.00 per person |
| E002 | Fundraiser | Campus Photo Exhibition | 2026-12-18 | 80 | C004 | V001 The Hive | 300.00 | Target 2000.00, raised 500.00, setup 200.00, publicity 150.00 |
| E003 | Competition | Google Solutions Hackathon | 2026-12-20 | 2 | C002 | V003 RB 100 | 2000.00 | Prize 1000.00, 3 judges, 150.00 per judge |
| E004 | Workshop | Building with Claude | 2026-12-22 | 40 | C003 | V004 Databank 218 | 600.00 | Facilitator: Ama Owusu, fee 250.00, materials 0.00 per person |

## Registrations
| Event | Members to register |
|---|---|
| E001 Intro to Arduino | Nana, Eric |
| E002 Campus Photo Exhibition | Nana, John |
| E003 Google Solutions Hackathon | John, Emmanuel (the event is now full) |
| E004 Building with Claude | Kwame |

## Expenses
| Event | Description | Amount |
|---|---|---|
| E001 | Venue setup | 150.00 |
| E001 | Snacks | 100.00 |
| E002 | Photo printing | 250.00 |
| E002 | Posters | 100.00 |

## Expected results
| Event | Expected cost | How it is calculated | Budget | Expenses | Over budget? |
|---|---|---|---|---|---|
| E001 | 340.00 | 300 + 20 × 2 registered | 800.00 | 250.00 (remaining 550.00) | No |
| E002 | 350.00 | 200 + 150 | 300.00 | 350.00 (remaining -50.00) | **Yes** |
| E003 | 1450.00 | 1000 + 3 × 150 | 2000.00 | 0.00 | No |
| E004 | 250.00 | 250 + 0 × 1 registered | 600.00 | 0.00 | No |

## Try these to see the error handling
| Action | Expected result |
|---|---|
| Create another event at V003 RB 100 on 2026-12-20 | Booking refused (RB 100 is already booked on that date); the event is not added |
| Register Kwame for E003 | Refused, because the event is full (capacity 2) |
| Register Nana for E001 a second time | Refused, because she is already registered |
| Create member M006 with email `kofi.gmail.com` | Error: Email must contain @ |
| Create club C001 again | Error: Club ID already exists |
| Create a venue with capacity -5 | Error message; the venue is not created |
| Type `abc` when asked for a capacity | Error message, then asked again; the program keeps running |
| Type the date `20-12-2026` | Error message, then asked again (dates use YYYY-MM-DD) |
| Record an expense of 0 | Error message; the expense is not recorded |