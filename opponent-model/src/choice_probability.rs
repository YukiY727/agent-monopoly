#[derive(Debug, Clone, Copy, PartialEq)]
pub struct ChoiceProbability(f64);

impl ChoiceProbability {
    pub(crate) fn new(value: f64) -> Self {
        Self(value)
    }

    pub fn value(&self) -> f64 {
        self.0
    }
}
