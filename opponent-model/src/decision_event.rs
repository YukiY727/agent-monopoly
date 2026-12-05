//! 言葉の意味は docs/glossary.md を正本とする。

use serde::Deserialize;

#[derive(Debug)]
pub struct DecisionEvent {
    choices: Choices,
    chosen: Choice,
}

impl DecisionEvent {
    pub fn parse(line: &str) -> Result<Self, ParseError> {
        let raw: RawDecisionEvent = serde_json::from_str(line)
            .map_err(|error| ParseError(ParseErrorKind::InvalidJson(error)))?;
        let choices = Choices::from_raw(raw.choices).map_err(ParseError)?;
        if !choices.has(raw.chosen) {
            return Err(ParseError(ParseErrorKind::ChosenNotAmongChoices(
                raw.chosen,
            )));
        }
        Ok(Self {
            choices,
            chosen: raw.chosen,
        })
    }

    pub fn choices(&self) -> &Choices {
        &self.choices
    }

    pub fn chosen(&self) -> Choice {
        self.chosen
    }
}

/// Why not: DecisionEvent に直接 Deserialize を付けないのは、
/// serde_json で直接読むと parse の確かめを通らずに DecisionEvent を作れてしまうため。
#[derive(Deserialize)]
struct RawDecisionEvent {
    choices: Vec<Choice>,
    chosen: Choice,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum Choice {
    Buy,
    Pass,
}

#[derive(Debug)]
pub struct Choices(Vec<Choice>);

impl Choices {
    pub fn has(&self, choice: Choice) -> bool {
        self.0.contains(&choice)
    }

    fn from_raw(choices: Vec<Choice>) -> Result<Self, ParseErrorKind> {
        if choices.is_empty() {
            return Err(ParseErrorKind::EmptyChoices);
        }
        if has_duplicates(&choices) {
            return Err(ParseErrorKind::DuplicatedChoices);
        }
        Ok(Self(choices))
    }
}

fn has_duplicates(choices: &[Choice]) -> bool {
    choices
        .iter()
        .enumerate()
        .any(|(index, choice)| choices[..index].contains(choice))
}

/// Why not: serde_json::Error をそのまま返さないのは、
/// JSON を読むライブラリを替えても、呼ぶ側を直さずに済むようにするため。
#[derive(Debug)]
pub struct ParseError(ParseErrorKind);

impl ParseError {
    pub fn is_invalid_json(&self) -> bool {
        matches!(self.0, ParseErrorKind::InvalidJson(_))
    }

    pub fn is_chosen_not_among_choices(&self) -> bool {
        matches!(self.0, ParseErrorKind::ChosenNotAmongChoices(_))
    }

    pub fn is_duplicated_choices(&self) -> bool {
        matches!(self.0, ParseErrorKind::DuplicatedChoices)
    }

    pub fn is_empty_choices(&self) -> bool {
        matches!(self.0, ParseErrorKind::EmptyChoices)
    }
}

#[derive(Debug)]
enum ParseErrorKind {
    InvalidJson(serde_json::Error),
    ChosenNotAmongChoices(Choice),
    DuplicatedChoices,
    EmptyChoices,
}

impl std::fmt::Display for ParseError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match &self.0 {
            ParseErrorKind::InvalidJson(error) => {
                write!(formatter, "判断イベントを読めませんでした: {error}")
            }
            ParseErrorKind::ChosenNotAmongChoices(chosen) => {
                write!(
                    formatter,
                    "選んだ選択肢 {chosen:?} が、選べた選択肢の一覧にありません"
                )
            }
            ParseErrorKind::DuplicatedChoices => {
                write!(
                    formatter,
                    "選べた選択肢の一覧に、同じ選択肢が2回以上あります"
                )
            }
            ParseErrorKind::EmptyChoices => {
                write!(formatter, "選べた選択肢の一覧が空です")
            }
        }
    }
}

impl std::error::Error for ParseError {}
