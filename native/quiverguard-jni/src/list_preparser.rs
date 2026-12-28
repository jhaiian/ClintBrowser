const ENV: [&str; 3] = ["ublock", "chromium", "mobile"];

const HOSTS_REDIRECT_NAMES: [&str; 5] = [
    "0.0.0.0",
    "broadcasthost",
    "local",
    "localhost",
    "localhost.localdomain",
];

pub struct PreparedList {
    pub text: String,
    pub rule_lines: u32,
    pub comment_lines: u32,
    pub empty_lines: u32,
}

struct Condition {
    known: bool,
    discard: bool,
}

enum Directive<'a> {
    If(&'a str),
    Else,
    EndIf,
}

pub fn prepare(list: &str) -> PreparedList {
    let list = list.strip_prefix('\u{feff}').unwrap_or(list);
    let mut prepared = PreparedList {
        text: String::with_capacity(list.len()),
        rule_lines: 0,
        comment_lines: 0,
        empty_lines: 0,
    };
    let mut conditions: Vec<Condition> = Vec::new();
    let mut discarding = false;

    for line in list.lines() {
        if let Some(directive) = parse_directive(line) {
            match directive {
                Directive::If(expr) => {
                    let result = evaluate_expr(expr);
                    conditions.push(Condition {
                        known: result.is_some(),
                        discard: result == Some(false),
                    });
                }
                Directive::Else => {
                    if let Some(top) = conditions.last_mut() {
                        top.discard = !top.discard;
                    }
                }
                Directive::EndIf => {
                    conditions.pop();
                }
            }
            discarding = conditions.iter().any(|c| c.known && c.discard);
            prepared.comment_lines += 1;
            continue;
        }

        if discarding {
            prepared.comment_lines += 1;
            continue;
        }

        let trimmed = line.trim();
        if trimmed.is_empty() {
            prepared.empty_lines += 1;
        } else if is_comment(trimmed) {
            prepared.comment_lines += 1;
        } else if let Some(hosts) = hosts_entry(trimmed) {
            if hosts.is_empty() {
                prepared.comment_lines += 1;
            } else {
                for host in &hosts {
                    push_hostname_rule(&mut prepared.text, host);
                }
                prepared.rule_lines += 1;
            }
        } else if is_hostname_ascii(trimmed) {
            push_hostname_rule(&mut prepared.text, trimmed);
            prepared.rule_lines += 1;
        } else {
            prepared.text.push_str(trimmed);
            prepared.text.push('\n');
            prepared.rule_lines += 1;
        }
    }

    prepared
}

fn parse_directive(line: &str) -> Option<Directive<'_>> {
    let rest = line.strip_prefix("!#")?;
    if let Some(expr) = keyword_tail(rest, "if") {
        return Some(Directive::If(expr.trim()));
    }
    if keyword_tail(rest, "else").is_some() {
        return Some(Directive::Else);
    }
    keyword_tail(rest, "endif").map(|_| Directive::EndIf)
}

fn keyword_tail<'a>(text: &'a str, keyword: &str) -> Option<&'a str> {
    let tail = text.strip_prefix(keyword)?;
    match tail.bytes().next() {
        Some(b) if b.is_ascii_alphanumeric() || b == b'_' => None,
        _ => Some(tail),
    }
}

fn evaluate_expr(expr: &str) -> Option<bool> {
    let expr = expr
        .strip_prefix('(')
        .and_then(|inner| inner.strip_suffix(')'))
        .unwrap_or(expr);
    let mut words = expr.split_whitespace();
    let first = words.next()?;
    if first.starts_with('|') || first.starts_with('&') {
        return None;
    }
    let mut result = evaluate_token(first);
    while let Some(operator) = words.next() {
        let state = evaluate_token(words.next()?)?;
        result = match operator {
            "||" => Some(result == Some(true) || state),
            "&&" => match result {
                Some(true) => Some(state),
                other => other,
            },
            _ => return None,
        };
    }
    result
}

fn evaluate_token(token: &str) -> Option<bool> {
    let (negated, name) = match token.strip_prefix('!') {
        Some(name) => (true, name),
        None => (false, token),
    };
    let state = match token_state(name) {
        Some(state) => state,
        None if name.starts_with("cap_") => "false",
        None => return None,
    };
    Some((state == "false" && negated) || ENV.contains(&state) != negated)
}

fn token_state(name: &str) -> Option<&'static str> {
    Some(match name {
        "ext_ublock" => "ublock",
        "ext_ubol" => "ubol",
        "ext_devbuild" => "devbuild",
        "env_brave" => "brave",
        "env_chromium" | "adguard_ext_chromium" | "adguard_ext_opera" => "chromium",
        "env_edge" | "adguard_ext_edge" => "edge",
        "env_firefox" | "adguard_ext_firefox" => "firefox",
        "env_legacy" => "legacy",
        "env_mobile" => "mobile",
        "env_mv3" | "adguard_ext_chromium_mv3" => "mv3",
        "env_safari" => "safari",
        "cap_html_filtering" => "html_filtering",
        "cap_ipaddress" => "ipaddress",
        "adguard" => "adguard",
        "false"
        | "ext_abp"
        | "adguard_app_android"
        | "adguard_app_cli"
        | "adguard_app_ios"
        | "adguard_app_mac"
        | "adguard_app_windows"
        | "adguard_ext_android_cb"
        | "adguard_ext_safari" => "false",
        _ => return None,
    })
}

fn is_comment(line: &str) -> bool {
    if line.starts_with('!') || line.starts_with('[') {
        return true;
    }
    let mut chars = line.chars();
    chars.next() == Some('#') && !matches!(chars.next(), Some('#' | '@' | '?' | '$' | '%'))
}

fn hosts_entry(line: &str) -> Option<Vec<String>> {
    let sink_end = line
        .find(|c: char| {
            !(c.is_ascii_alphanumeric() || matches!(c, '_' | '%' | '.' | ':' | '[' | ']' | '-'))
        })
        .unwrap_or(line.len());
    if sink_end == 0 {
        return None;
    }
    let rest = &line[sink_end..];
    if !rest.starts_with(char::is_whitespace) {
        return None;
    }
    let names = rest.split('#').next().unwrap_or_default();
    if names.contains('$') {
        return None;
    }
    Some(
        names
            .split_whitespace()
            .map(str::to_ascii_lowercase)
            .filter(|host| is_hostname_ascii(host) && !is_hosts_redirect(host))
            .collect(),
    )
}

fn is_hostname_ascii(host: &str) -> bool {
    let (head, last) = match host.rsplit_once('.') {
        Some((head, last)) => (Some(head), last),
        None => (None, host),
    };
    let last = last.as_bytes();
    let valid_last = last.len() >= 2
        && is_label_char(last[0])
        && is_label_char(last[last.len() - 1])
        && last.iter().all(|&b| is_label_char(b) || b == b'-');
    valid_last && head.is_none_or(|head| head.split('.').all(is_inner_label))
}

fn is_inner_label(label: &str) -> bool {
    let bytes = label.as_bytes();
    !bytes.is_empty()
        && is_label_char(bytes[0])
        && bytes.iter().all(|&b| is_label_char(b) || b == b'_' || b == b'-')
}

fn is_label_char(b: u8) -> bool {
    b.is_ascii_digit() || b.is_ascii_lowercase()
}

fn is_hosts_redirect(host: &str) -> bool {
    HOSTS_REDIRECT_NAMES.iter().any(|name| host.ends_with(*name))
        || host.rfind("ip6-").is_some_and(|index| {
            let tail = &host[index + 4..];
            !tail.is_empty() && tail.bytes().all(|b| b.is_ascii_alphanumeric() || b == b'_')
        })
}

fn push_hostname_rule(text: &mut String, host: &str) {
    text.push_str("||");
    text.push_str(host);
    text.push_str("^\n");
}
