use serde::Deserialize;

/// 判断イベント。プレイヤーが何かを選んだ瞬間の記録1件。
#[derive(Debug, Deserialize)]
pub struct DecisionEvent {
    choices: Choices,
    chosen: Choice,
}

/// 選択肢。そのとき選べた行動の1つ。
#[derive(Debug, Clone, Copy, PartialEq, Eq, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum Choice {
    Buy,
    Pass,
}

/// そのとき選べた選択肢の一覧。選ばなかったものも含む。
#[derive(Debug, Deserialize)]
#[serde(transparent)]
pub struct Choices(Vec<Choice>);

impl Choices {
    pub fn has(&self, choice: Choice) -> bool {
        self.0.contains(&choice)
    }
}

impl DecisionEvent {
    /// JSON の1行を判断イベントに変える。
    pub fn parse(line: &str) -> Result<Self, ParseError> {
        let event: Self = serde_json::from_str(line)
            .map_err(|error| ParseError(ParseErrorKind::InvalidJson(error)))?;
        if !event.choices.has(event.chosen) {
            return Err(ParseError(ParseErrorKind::ChosenNotAmongChoices(event.chosen)));
        }
        Ok(event)
    }

    pub fn choices(&self) -> &Choices {
        &self.choices
    }

    pub fn chosen(&self) -> Choice {
        self.chosen
    }
}

/// 判断イベントを読むのに失敗したこと。
///
/// Why not: serde_json::Error をそのまま返さないのは、
/// JSON を読むライブラリを替えても、呼ぶ側を直さずに済むようにするため。
#[derive(Debug)]
pub struct ParseError(ParseErrorKind);

#[derive(Debug)]
enum ParseErrorKind {
    InvalidJson(serde_json::Error),
    ChosenNotAmongChoices(Choice),
}

impl std::fmt::Display for ParseError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match &self.0 {
            ParseErrorKind::InvalidJson(error) => {
                write!(formatter, "判断イベントを読めませんでした: {error}")
            }
            ParseErrorKind::ChosenNotAmongChoices(chosen) => {
                write!(formatter, "選んだ選択肢 {chosen:?} が、選べた選択肢の一覧にありません")
            }
        }
    }
}

impl std::error::Error for ParseError {}
