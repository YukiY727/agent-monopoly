use opponent_model::{Choice, DecisionEvent};

#[test]
fn buy_decision_event_tells_which_choice_was_chosen() {
    // Given: 「買うか」の判断で「買う」を選んだ判断イベント1件
    let line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["buy","pass"],"chosen":"buy"}"#;

    // When: JSON の1行を読む
    let event = DecisionEvent::parse(line).unwrap();

    // Then: 選んだ選択肢は「買う」
    assert_eq!(event.chosen(), Choice::Buy);
}

#[test]
fn decision_event_keeps_choices_that_were_not_chosen() {
    // Given: 「買う」と「見送る」から「買う」を選んだ判断イベント1件
    let line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["buy","pass"],"chosen":"buy"}"#;

    // When: JSON の1行を読む
    let event = DecisionEvent::parse(line).unwrap();

    // Then: 選ばなかった「見送る」も、選べた選択肢として残っている
    assert_eq!(event.choices(), [Choice::Buy, Choice::Pass]);
}
