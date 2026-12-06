/// Why not: 理由ごとに別の型にせず LearnError と同じ形にしたのは、
/// 測れない理由が増えても、呼ぶ側の型を変えずに済むようにするため。
#[derive(Debug)]
pub struct MeasureError(MeasureErrorKind);

impl MeasureError {
    pub(crate) fn no_decision_events() -> Self {
        Self(MeasureErrorKind::NoDecisionEvents)
    }

    pub fn is_no_decision_events(&self) -> bool {
        matches!(self.0, MeasureErrorKind::NoDecisionEvents)
    }
}

#[derive(Debug)]
enum MeasureErrorKind {
    NoDecisionEvents,
}

impl std::fmt::Display for MeasureError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self.0 {
            MeasureErrorKind::NoDecisionEvents => {
                write!(
                    formatter,
                    "選ぶ余地のある判断イベントが1件も無いので、負の対数尤度を測れません"
                )
            }
        }
    }
}

impl std::error::Error for MeasureError {}
