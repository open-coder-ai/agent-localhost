Feature: Stock balances

  The QA items are part of the shared database.

  Scenario: Goods in and out change the balance
    Given the stock of QA-BOLT-M8 is 100
    When 30 of QA-BOLT-M8 come in
    And 4 of QA-BOLT-M8 go out
    Then the balance of QA-BOLT-M8 becomes 126

  Scenario: A movement delivered twice is booked once
    Given the stock of QA-WASHER-8 is 50
    When 12 of QA-WASHER-8 come in
    And the same movement is delivered again
    And 1 of QA-WASHER-8 come in
    Then the balance of QA-WASHER-8 becomes 63

  Scenario Outline: Falling below the reorder level is announced once
    Given the stock of <item> is <start>
    When <out> of <item> go out
    And 1 of <item> go out
    Then the balance of <item> becomes <end>
    And one low-stock event is published for <item> with quantity <left> and reorder level <level>

    Examples:
      | item       | start | out | left | end | level |
      | QA-BOLT-M8 | 30    | 10  | 20   | 19  | 25    |
      | QA-NUT-M8  | 45    | 6   | 39   | 38  | 40    |

  Scenario: A stocktake sets the balance and accounting is told
    Given the stock of QA-HINGE-40 is 44
    And there are no stocktakes of QA-HINGE-40 yet
    When stocktake C1 counts 40 of QA-HINGE-40 at "2026-12-20T14:00:00+01:00"
    Then the balance of QA-HINGE-40 becomes 40
    And the database has stocktake C1 with 44 before and 40 counted at "2026-12-20 13:00:00"
    And the stocktake history of QA-HINGE-40 is:
      | counted at           | previous | counted | note |
      | 2026-12-20T13:00:00Z | 44       | 40      |      |
    And accounting receives an adjustment for stocktake C1 of QA-HINGE-40: 44 to 40, difference -4

  Scenario: A stocktake that finds too little raises the alarm
    Given the stock of QA-NUT-M8 is 80
    When stocktake C1 counts 12 of QA-NUT-M8 at "2026-12-20T16:00:00Z"
    Then the balance of QA-NUT-M8 becomes 12
    And one low-stock event is published for QA-NUT-M8 with quantity 12 and reorder level 40
    And accounting receives an adjustment for stocktake C1 of QA-NUT-M8: 80 to 12, difference -68

  Scenario: The history shows the ten newest stocktakes first
    Given the stock of QA-SCREW-440 is 100
    And there are no stocktakes of QA-SCREW-440 yet
    When these stocktakes of QA-SCREW-440 arrive:
      | count | counted | counted at                | note   |
      | D01   | 101     | 2026-11-01T08:00:00+01:00 | day 1  |
      | D02   | 102     | 2026-11-02T08:00:00+01:00 | day 2  |
      | D03   | 103     | 2026-11-03T08:00:00+01:00 | day 3  |
      | D04   | 104     | 2026-11-04T08:00:00+01:00 | day 4  |
      | D05   | 105     | 2026-11-05T08:00:00+01:00 | day 5  |
      | D06   | 106     | 2026-11-06T08:00:00+01:00 | day 6  |
      | D07   | 107     | 2026-11-07T08:00:00+01:00 | day 7  |
      | D08   | 108     | 2026-11-08T08:00:00+01:00 | day 8  |
      | D09   | 109     | 2026-11-09T08:00:00+01:00 | day 9  |
      | D10   | 110     | 2026-11-10T08:00:00+01:00 | day 10 |
      | D11   | 111     | 2026-11-11T08:00:00+01:00 | day 11 |
      | D12   | 112     | 2026-11-12T08:00:00+01:00 | day 12 |
    Then the balance of QA-SCREW-440 becomes 112
    And the stocktake history of QA-SCREW-440 is:
      | counted at           | previous | counted | note   |
      | 2026-11-12T07:00:00Z | 111      | 112     | day 12 |
      | 2026-11-11T07:00:00Z | 110      | 111     | day 11 |
      | 2026-11-10T07:00:00Z | 109      | 110     | day 10 |
      | 2026-11-09T07:00:00Z | 108      | 109     | day 9  |
      | 2026-11-08T07:00:00Z | 107      | 108     | day 8  |
      | 2026-11-07T07:00:00Z | 106      | 107     | day 7  |
      | 2026-11-06T07:00:00Z | 105      | 106     | day 6  |
      | 2026-11-05T07:00:00Z | 104      | 105     | day 5  |
      | 2026-11-04T07:00:00Z | 103      | 104     | day 4  |
      | 2026-11-03T07:00:00Z | 102      | 103     | day 3  |

  Scenario: A stocktake delivered again changes nothing
    Given the stock of QA-BRACKET-L is 7
    When stocktake C1 counts 20 of QA-BRACKET-L at "2026-12-01T09:00:00Z"
    Then the balance of QA-BRACKET-L becomes 20
    When 5 of QA-BRACKET-L come in
    Then the balance of QA-BRACKET-L becomes 25
    When stocktake C1 counts 20 of QA-BRACKET-L at "2026-12-01T09:00:00Z"
    And stocktake C2 counts 26 of QA-BRACKET-L at "2026-12-02T09:00:00Z"
    Then accounting receives an adjustment for stocktake C2 of QA-BRACKET-L: 25 to 26, difference 1

  Scenario Outline: The reorder level in the database decides when the alarm is raised
    Given the reorder level of QA-GASKET-12 is <level>
    And the stock of QA-GASKET-12 is 70
    When <out> of QA-GASKET-12 go out
    Then the balance of QA-GASKET-12 becomes <end>
    And one low-stock event is published for QA-GASKET-12 with quantity <end> and reorder level <level>

    Examples:
      | level | out | end |
      | 60    | 15  | 55  |
      | 20    | 55  | 15  |
