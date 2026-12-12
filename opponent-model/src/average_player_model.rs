use crate::choice_probability::ChoiceProbability;
use crate::decision_event::{Choice, DecisionEvent};
use crate::learn_error::LearnError;
use crate::measure_error::MeasureError;
use crate::negative_log_likelihood::NegativeLogLikelihood;

#[derive(Debug)]
pub struct AveragePlayerModel {
    buy_count: usize,
    pass_count: usize,
}

impl AveragePlayerModel {
    /// 出典: [Murphy 2022] 4.2.3 節 式 (4.25)（最尤推定）。
    ///
    /// Why not: ラプラスのならし（回数に 1 を足す）を入れないのは、本物のログには
    /// 「買う」と「見送る」の両方が十分に入っていて、確率が 0 になることはほとんど無いから。
    /// 一度も選ばれなかった選択肢の確率は 0 になり、負の対数尤度は無限大になる。
    /// 無限大が出たら、ならしを入れることを考え直す。
    pub fn learn(events: &[DecisionEvent]) -> Result<Self, LearnError> {
        let events_with_room_to_choose: Vec<&DecisionEvent> =
            keep_events_with_room_to_choose(events);
        if events_with_room_to_choose.is_empty() {
            return Err(LearnError::no_events_with_room_to_choose());
        }
        Ok(Self {
            buy_count: count_chosen(&events_with_room_to_choose, Choice::Buy),
            pass_count: count_chosen(&events_with_room_to_choose, Choice::Pass),
        })
    }

    pub fn predict_probability(&self, choice: Choice) -> ChoiceProbability {
        let chosen_count = match choice {
            Choice::Buy => self.buy_count,
            Choice::Pass => self.pass_count,
        };
        let total_count = self.buy_count + self.pass_count;
        ChoiceProbability::new(chosen_count as f64 / total_count as f64)
    }

    /// 出典: [Murphy 2022] 10.3.2.1 節 式 (10.58)。
    ///
    /// Why not: 4.2.1 節 式 (4.6) の合計ではなく平均にしたのは、判断イベントの数が違うデータどうしでも比べられるようにするため。
    pub fn measure_negative_log_likelihood(
        &self,
        events: &[DecisionEvent],
    ) -> Result<NegativeLogLikelihood, MeasureError> {
        let events_with_room_to_choose: Vec<&DecisionEvent> =
            keep_events_with_room_to_choose(events);
        if events_with_room_to_choose.is_empty() {
            return Err(MeasureError::no_events_with_room_to_choose());
        }
        let sum_of_negative_log_likelihood: f64 = events_with_room_to_choose
            .iter()
            .map(|event| -self.predict_probability(event.chosen()).value().ln())
            .sum();
        Ok(NegativeLogLikelihood::new(
            sum_of_negative_log_likelihood / events_with_room_to_choose.len() as f64,
        ))
    }
}

fn keep_events_with_room_to_choose(events: &[DecisionEvent]) -> Vec<&DecisionEvent> {
    events
        .iter()
        .filter(|event| has_both_buy_and_pass(event))
        .collect()
}

/// Why not: 選択肢が1つしかなかった判断を数えないのは、
/// 選ぶ余地がなかった判断はプレイヤーの好みの証拠にならないから。
fn has_both_buy_and_pass(event: &DecisionEvent) -> bool {
    let choices = event.choices();
    choices.has(Choice::Buy) && choices.has(Choice::Pass)
}

fn count_chosen(events: &[&DecisionEvent], choice: Choice) -> usize {
    events
        .iter()
        .filter(|event| event.chosen() == choice)
        .count()
}
