#[derive(Debug, Clone, Copy, PartialEq)]
pub struct ChoiceProbability(f64);

impl ChoiceProbability {
    /// Why not: 範囲の外を Result で返さずに止めるのは、この型を crate の中でしか作らず、
    /// 範囲の外になるのは呼ぶ側のバグだけだから。
    pub(crate) fn new(value: f64) -> Self {
        assert!(
            (0.0..=1.0).contains(&value),
            "選択肢を選ぶ確率は 0 以上 1 以下でなければいけません: {value}"
        );
        Self(value)
    }

    pub fn value(&self) -> f64 {
        self.0
    }
}

#[cfg(test)]
mod tests {
    use super::ChoiceProbability;

    #[test]
    #[should_panic]
    fn choice_probability_above_one_cannot_be_made() {
        // Given / When: 1 より大きい確率を作ろうとする
        // Then: 作れずに止まる
        ChoiceProbability::new(1.5);
    }

    #[test]
    #[should_panic]
    fn choice_probability_that_is_not_a_number_cannot_be_made() {
        // Given / When: 0÷0 の NaN で確率を作ろうとする
        // Then: 作れずに止まる
        ChoiceProbability::new(f64::NAN);
    }
}
