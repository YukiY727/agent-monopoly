/// Why not: 理由ごとに別の型にせず ParseError と同じ形にしたのは、
/// 学べない理由が増えても、呼ぶ側の型を変えずに済むようにするため。
#[derive(Debug)]
pub struct LearnError(LearnErrorKind);

impl LearnError {
    pub(crate) fn no_events_with_room_to_choose() -> Self {
        Self(LearnErrorKind::NoEventsWithRoomToChoose)
    }

    pub fn is_no_events_with_room_to_choose(&self) -> bool {
        matches!(self.0, LearnErrorKind::NoEventsWithRoomToChoose)
    }
}

#[derive(Debug)]
enum LearnErrorKind {
    NoEventsWithRoomToChoose,
}

impl std::fmt::Display for LearnError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self.0 {
            LearnErrorKind::NoEventsWithRoomToChoose => {
                write!(
                    formatter,
                    "選ぶ余地のある判断イベントが1件も無いので、学べません"
                )
            }
        }
    }
}

impl std::error::Error for LearnError {}
