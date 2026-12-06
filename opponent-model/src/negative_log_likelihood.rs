#[derive(Debug, Clone, Copy, PartialEq)]
pub struct NegativeLogLikelihood(f64);

impl NegativeLogLikelihood {
    /// Why not: 範囲の外を Result で返さずに止めるのは、この型を crate の中でしか作らず、
    /// 範囲の外になるのは呼ぶ側のバグだけだから（ChoiceProbability と同じ）。
    pub(crate) fn new(value: f64) -> Self {
        assert!(
            0.0 <= value,
            "負の対数尤度は 0 以上でなければいけません: {value}"
        );
        Self(value)
    }

    pub fn value(&self) -> f64 {
        self.0
    }
}

#[cfg(test)]
mod tests {
    use super::NegativeLogLikelihood;

    #[test]
    #[should_panic]
    fn 負の対数尤度は負の値だと作れない() {
        // Given / When: 負の値で負の対数尤度を作ろうとする
        // Then: 作れずに止まる
        NegativeLogLikelihood::new(-0.1);
    }

    #[test]
    #[should_panic]
    fn 負の対数尤度は数字でないと作れない() {
        // Given / When: 0÷0 の NaN で負の対数尤度を作ろうとする
        // Then: 作れずに止まる
        NegativeLogLikelihood::new(f64::NAN);
    }

    #[test]
    fn 負の対数尤度は無限大でも作れる() {
        // Given / When: 無限大で負の対数尤度を作る
        // Then: 作れて、値は無限大のまま
        // Why not: 無限大を弾かないのは、ならしを入れず、一度も選ばれなかった選択肢で −ln 0 = ∞ になるのを許すと決めたから
        assert_eq!(
            NegativeLogLikelihood::new(f64::INFINITY).value(),
            f64::INFINITY
        );
    }
}
