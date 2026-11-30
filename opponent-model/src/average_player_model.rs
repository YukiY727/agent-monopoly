use crate::choice_probability::ChoiceProbability;
use crate::decision_event::{Choice, DecisionEvent};

pub struct AveragePlayerModel {
    buy_probability: ChoiceProbability,
}

impl AveragePlayerModel {
    pub fn learn(events: &[DecisionEvent]) -> Self {
        let buy_count = events
            .iter()
            .filter(|event| event.chosen() == Choice::Buy)
            .count();
        let share = buy_count as f64 / events.len() as f64;
        Self {
            buy_probability: ChoiceProbability::new(share),
        }
    }

    pub fn predict_probability(&self, _choice: Choice) -> ChoiceProbability {
        self.buy_probability
    }
}
