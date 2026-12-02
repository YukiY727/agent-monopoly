/// Why not: 理由ごとに別の型にせず ParseError と同じ形にしたのは、
/// 学べない理由が増えても、呼ぶ側の型を変えずに済むようにするため。
#[derive(Debug)]
pub struct LearnError(LearnErrorKind);

impl LearnError {
    pub(crate) fn no_decision_events() -> Self {
        Self(LearnErrorKind::NoDecisionEvents)
    }

    pub fn is_no_decision_events(&self) -> bool {
        matches!(self.0, LearnErrorKind::NoDecisionEvents)
    }
}

#[derive(Debug)]
enum LearnErrorKind {
    NoDecisionEvents,
}

impl std::fmt::Display for LearnError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self.0 {
            LearnErrorKind::NoDecisionEvents => {
                write!(formatter, "判断イベントが1件も無いので、学べません")
            }
        }
    }
}

impl std::error::Error for LearnError {}
