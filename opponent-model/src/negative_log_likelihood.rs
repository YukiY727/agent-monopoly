#[derive(Debug, Clone, Copy, PartialEq)]
pub struct NegativeLogLikelihood(f64);

impl NegativeLogLikelihood {
    pub(crate) fn new(value: f64) -> Self {
        Self(value)
    }

    pub fn value(&self) -> f64 {
        self.0
    }
}
