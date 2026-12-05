use opponent_model::{AveragePlayerModel, Choice, DecisionEvent};

fn buy_property_decision_event(chosen: Choice) -> DecisionEvent {
    let chosen = match chosen {
        Choice::Buy => "buy",
        Choice::Pass => "pass",
    };
    let line = format!(
        r#"{{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["buy","pass"],"chosen":"{chosen}"}}"#
    );
    DecisionEvent::parse(&line).unwrap()
}

#[test]
fn average_player_model_predicts_buy_probability_as_share_of_buy_decisions() {
    // Given: 4件のうち3件で「買う」を選んだ判断イベント
    let events = vec![
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Pass),
        buy_property_decision_event(Choice::Buy),
    ];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let model = AveragePlayerModel::learn(&events).unwrap();

    // Then: 「買う」を選ぶ確率は 3/4
    // 3/4 = 0.75 は2進数の小数で誤差なく表せるので、誤差を許さずに比べる
    assert_eq!(model.predict_probability(Choice::Buy).value(), 0.75);
}

#[test]
fn average_player_model_predicts_probabilities_of_buy_and_pass_that_sum_to_one() {
    // Given: 4件のうち3件で「買う」、1件で「見送る」を選んだ判断イベント
    let events = vec![
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Pass),
        buy_property_decision_event(Choice::Buy),
    ];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let model = AveragePlayerModel::learn(&events).unwrap();

    // Then: 「買う」と「見送る」を選ぶ確率を足すと 1
    // 3/4 と 1/4 は2進数の小数で誤差なく表せるので、誤差を許さずに比べる
    let buy_probability = model.predict_probability(Choice::Buy).value();
    let pass_probability = model.predict_probability(Choice::Pass).value();
    assert_eq!(buy_probability + pass_probability, 1.0);
}

#[test]
fn average_player_model_predicts_buy_probability_of_one_when_every_decision_was_buy() {
    // Given: 3件とも「買う」を選んだ判断イベント
    let events = vec![
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
    ];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let model = AveragePlayerModel::learn(&events).unwrap();

    // Then: 「買う」を選ぶ確率は 1
    // 3/3 は割り切れて誤差が出ないので、誤差を許さずに比べる
    assert_eq!(model.predict_probability(Choice::Buy).value(), 1.0);
}

#[test]
fn average_player_model_predicts_buy_probability_of_zero_when_every_decision_was_pass() {
    // Given: 3件とも「見送る」を選んだ判断イベント
    let events = vec![
        buy_property_decision_event(Choice::Pass),
        buy_property_decision_event(Choice::Pass),
        buy_property_decision_event(Choice::Pass),
    ];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let model = AveragePlayerModel::learn(&events).unwrap();

    // Then: 「買う」を選ぶ確率は 0
    // 0/3 は割り切れて誤差が出ないので、誤差を許さずに比べる
    assert_eq!(model.predict_probability(Choice::Buy).value(), 0.0);
}

#[test]
fn average_player_model_refuses_to_learn_from_no_decision_events() {
    // Given: 判断イベントが1件も無い
    let events: Vec<DecisionEvent> = vec![];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let result = AveragePlayerModel::learn(&events);

    // Then: 判断イベントが無い、という理由で学ぶのを断る
    assert!(result.unwrap_err().is_no_decision_events());
}

#[test]
fn average_player_model_ignores_decision_events_where_pass_was_the_only_choice() {
    // Given: 「買う」と「見送る」の両方を選べて「買う」を選んだ判断イベント2件と、
    //        お金が足りないなどで「見送る」しか選べなかった判断イベント1件
    let pass_only_line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["pass"],"chosen":"pass"}"#;
    let events = vec![
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
        DecisionEvent::parse(pass_only_line).unwrap(),
    ];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let model = AveragePlayerModel::learn(&events).unwrap();

    // Then: 選ぶ余地のなかった判断は数えず、「買う」を選ぶ確率は 2/2
    // 2/2 は割り切れて誤差が出ないので、誤差を許さずに比べる
    assert_eq!(model.predict_probability(Choice::Buy).value(), 1.0);
}

#[test]
fn average_player_model_refuses_to_learn_when_no_decision_event_had_a_real_choice() {
    // Given: 「見送る」しか選べなかった判断イベントだけ
    let pass_only_line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["pass"],"chosen":"pass"}"#;
    let events = vec![DecisionEvent::parse(pass_only_line).unwrap()];

    // When: 平均の人のモデルが、判断イベントから学ぶ
    let result = AveragePlayerModel::learn(&events);

    // Then: 数えられる判断イベントが無い、という理由で学ぶのを断る
    assert!(result.unwrap_err().is_no_decision_events());
}

#[test]
fn average_player_model_measures_mean_negative_log_likelihood_murphy_2022_eq_4_6() {
    // Given: 4件のうち3件で「買う」を選んだ判断イベントと、そこから学んだ平均の人のモデル
    let events = vec![
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Pass),
        buy_property_decision_event(Choice::Buy),
    ];
    let model = AveragePlayerModel::learn(&events).unwrap();

    // When: 同じ判断イベントで、負の対数尤度を測る
    let negative_log_likelihood = model.measure_negative_log_likelihood(&events);

    // Then: −(3 × ln 0.75 + ln 0.25) ÷ 4
    // ln は2進数の小数で誤差なく表せないので、f64 の計算の誤差（1e-15 程度）より十分大きい 1e-12 まで許す
    let expected = -(3.0 * 0.75_f64.ln() + 0.25_f64.ln()) / 4.0;
    assert!((negative_log_likelihood.value() - expected).abs() < 1e-12);
}

#[test]
fn average_player_model_measures_negative_log_likelihood_ignoring_pass_only_decision_events() {
    // Given: 4件のうち3件で「買う」を選んだ判断イベントから学んだ平均の人のモデルと、
    //        測る判断イベントとして、両方選べて「買う」を選んだもの1件と、「見送る」しか選べなかったもの1件
    let model = AveragePlayerModel::learn(&[
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Buy),
        buy_property_decision_event(Choice::Pass),
        buy_property_decision_event(Choice::Buy),
    ])
    .unwrap();
    let pass_only_line = r#"{"game_id":"g1","turn":3,"seq":0,"player_id":"p2","decision_type":"buy_property","choices":["pass"],"chosen":"pass"}"#;
    let events = vec![
        buy_property_decision_event(Choice::Buy),
        DecisionEvent::parse(pass_only_line).unwrap(),
    ];

    // When: 負の対数尤度を測る
    let negative_log_likelihood = model.measure_negative_log_likelihood(&events);

    // Then: 選ぶ余地のなかった判断は数えず、−ln 0.75 ÷ 1
    // ln は2進数の小数で誤差なく表せないので、f64 の計算の誤差（1e-15 程度）より十分大きい 1e-12 まで許す
    let expected = -0.75_f64.ln();
    assert!((negative_log_likelihood.value() - expected).abs() < 1e-12);
}
