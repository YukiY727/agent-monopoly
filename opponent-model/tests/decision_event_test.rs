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

    // Then: 選んだ「買う」も、選ばなかった「見送る」も、選べた選択肢として残っている
    assert!(event.choices().has(Choice::Buy));
    assert!(event.choices().has(Choice::Pass));
}

#[test]
fn decision_event_whose_chosen_is_not_among_choices_is_rejected() {
    // Given: 選べたのは「見送る」だけなのに、「買う」を選んだことになっている1行
    let line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["pass"],"chosen":"buy"}"#;

    // When: JSON の1行を読む
    let result = DecisionEvent::parse(line);

    // Then: 選んだ選択肢が一覧にない、という理由で拒否される
    assert!(result.unwrap_err().is_chosen_not_among_choices());
}

#[test]
fn decision_event_with_unknown_choice_is_rejected() {
    // Given: 知らない選択肢「抵当に入れる」を選んだことになっている1行
    let line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["buy","pass"],"chosen":"mortgage"}"#;

    // When: JSON の1行を読む
    let result = DecisionEvent::parse(line);

    // Then: JSON の中身が決めた形に合わない、という理由で拒否される
    assert!(result.unwrap_err().is_invalid_json());
}

#[test]
fn line_that_is_not_json_is_rejected() {
    // Given: 途中で切れていて、JSON として読めない1行
    let line = r#"{"game_id":"g1","turn":3,"#;

    // When: JSON の1行を読む
    let result = DecisionEvent::parse(line);

    // Then: JSON として読めない、という理由で拒否される
    assert!(result.unwrap_err().is_invalid_json());
}

#[test]
fn decision_event_with_duplicated_choices_is_rejected() {
    // Given: 選択肢の一覧に「買う」が2回ある1行
    let line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["buy","buy"],"chosen":"buy"}"#;

    // When: JSON の1行を読む
    let result = DecisionEvent::parse(line);

    // Then: 選択肢が重なっている、という理由で拒否される
    assert!(result.unwrap_err().is_duplicated_choices());
}

#[test]
fn decision_event_with_no_choices_is_rejected() {
    // Given: 選択肢の一覧が空の1行
    let line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":[],"chosen":"buy"}"#;

    // When: JSON の1行を読む
    let result = DecisionEvent::parse(line);

    // Then: 選択肢の一覧が空、という理由で拒否される
    assert!(result.unwrap_err().is_empty_choices());
}
