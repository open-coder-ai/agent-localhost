Feature: Wall anchors

  Scenario: The new wall anchor is watched too
    Given the stock of QA-ANCHOR-10 is 70
    When 15 of QA-ANCHOR-10 go out
    Then the balance of QA-ANCHOR-10 becomes 55
    And one low-stock event is published for QA-ANCHOR-10 with quantity 55 and reorder level 60
