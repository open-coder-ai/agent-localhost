Feature: Taking an order

  Scenario: An order is paid and shipped
    When order QA-O-100 for "tea pot" over 2490 cents to "Harbour Street 1" comes in
    Then it is taken with payment QA-PAY-501 and shipment QA-SHIP-901

  Scenario: The card company refuses the card
    When order QA-O-DECLINED for "tea pot" over 2490 cents to "Harbour Street 1" comes in
    Then the answer is 402

  Scenario: The parcel company doesn't deliver to the address
    When order QA-O-200 for "tea pot" over 2490 cents to "Nowhere 0" comes in
    Then the answer is 422

  Scenario: The same order comes in once more
    Given order QA-O-300 for "cup" over 890 cents to "Harbour Street 1" was taken
    When order QA-O-300 for "cup" over 890 cents to "Harbour Street 1" comes in
    Then it is taken with payment QA-PAY-503 and shipment QA-SHIP-903

  Scenario: Nobody knows the order
    When order QA-O-UNKNOWN is looked up
    Then the answer is 404
