use crate::choice_probability::ChoiceProbability;
use crate::decision_event::{Choice, DecisionEvent};
use crate::learn_error::LearnError;

#[derive(Debug)]
pub struct AveragePlayerModel {
    buy_count: usize,
    pass_count: usize,
}

impl AveragePlayerModel {
    pub fn learn(events: &[DecisionEvent]) -> Result<Self, LearnError> {
        if events.is_empty() {
            return Err(LearnError::no_decision_events());
        }
        Ok(Self {
            buy_count: count_chosen(events, Choice::Buy),
            pass_count: count_chosen(events, Choice::Pass),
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
}

fn count_chosen(events: &[DecisionEvent], choice: Choice) -> usize {
    events
        .iter()
        .filter(|event| event.chosen() == choice)
        .count()
}
