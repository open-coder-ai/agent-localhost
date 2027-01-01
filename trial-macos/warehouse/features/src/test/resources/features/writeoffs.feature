Feature: Write-offs

  Scenario: Damaged goods leave the stock and accounting is told
    Given the stock of QA-BOLT-M8 is 90
    When write-off W1 takes 6 of QA-BOLT-M8 because of "water damage"
    Then the write-off is answered with 201
    And the balance of QA-BOLT-M8 becomes 84
    And accounting receives write-off W1 of QA-BOLT-M8 with quantity 6

  Scenario: The same write-off counts once
    Given the stock of QA-WASHER-8 is 300
    When write-off W2 takes 20 of QA-WASHER-8 because of "lost"
    Then the write-off is answered with 201
    When write-off W2 takes 20 of QA-WASHER-8 because of "lost"
    Then the write-off is answered with 200
    And the balance of QA-WASHER-8 becomes 280
