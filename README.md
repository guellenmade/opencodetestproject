# ATENTION
This software is 100% Ai. some features wont work and may be fixed in the future. this is only a product of my boredom. 

# HourlyQuote

A Vibecoded Spigot plugin that sends a random quote to all online players every hour. All players receive the same quote. Includes built-in WikiQuote integration for downloading quotes in multiple languages.

## Features

- Sends a random quote to all online players every hour
- Customizable quotes via JSON files (supports multi-line text)
- Built-in WikiQuote integration - download quotes in 24+ languages
- Language selector - switch between languages or use your own quotes
- Automatic setup: creates config and quote files on first run
- Supports Spigot API 1.21+

## How It Works

1. On first startup, the plugin creates a `plugins/HourlyQuote/` folder with:
   - `quotes.json` - your custom quotes
   - `config.json` - plugin configuration
2. Add your quotes to `quotes.json` or download WikiQuote quotes
3. Every hour, all online players receive the same random quote from the active source

## Building from Source

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build Steps

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd opencodetestproject
   ```

2. Build with Maven:
   ```bash
   mvn clean package
   ```

3. The compiled plugin will be at:
   ```
   target/HourlyQuote-1.1.jar
   ```

## Installation

1. Download or build `HourlyQuote-1.1.jar`

2. Copy the JAR file to your Spigot server's `plugins/` folder:
   ```
   your-server/
   └── plugins/
       └── HourlyQuote-1.1.jar
   ```

3. Restart your server or run the reload command:
   ```
   /reload
   ```

4. On first startup, the plugin creates:
   ```
   plugins/
   └── HourlyQuote/
       ├── quotes.json
       └── config.json
   ```

## Commands

### /hourlyquote

Admin commands for HourlyQuote:

| Command | Description |
|---------|-------------|
| `/hourlyquote quote [id]` | send a random or specific quote to the chat |
| `/hourlyquote cooldown <seconds>` | Set the cooldown between automatic quotes |
| `/hourlyquote lang <language\|none>` | Set the plugin language |
| `/hourlyquote quotedownload <language>` | Download WikiQuote quotes |
| `/hourlyquote reload` | Reload quotes from files |
| `/hourlyquote status` | Show plugin status |

## Language System

### Supported Languages

`en` `de` `fr` `es` `it` `pt` `ja` `zh` `ru` `pl` `nl` `sv` `ar` `uk` `cs` `fi` `no` `da` `hu` `ro` `tr` `ko` `id` `th`

### How Languages Work

- **`none`**: Uses only your custom `quotes.json` file (default)
- **Any language (e.g. `en`, `de`)**: Uses `wikiquotes_<lang>.json` **plus** your custom `quotes.json`. Both are combined so your own quotes are always included.

### Examples

Set language to English:
```
/hourlyquote lang en
```

Set language to German:
```
/hourlyquote lang de
```

Reset to custom quotes only:
```
/hourlyquote lang none
```

## Configuration

### config.json

```json
{
  "language": "none",
  "cooldownSeconds": 3600
}
```

- **`language`**: The active language or `none` for custom quotes only.
- **`cooldownSeconds`**: Delay (in seconds) between automatic quotes. Minimum is 10. Default is 3600 (1 hour).

### quotes.json (Custom Quotes)

Located at `plugins/HourlyQuote/quotes.json`. Each quote has a `messageid` (unique integer) and `messagecontent` (the text shown to players). Use `\n` for line breaks.

**Single quote:**

```json
[
  {
    "messageid": 1,
    "messagecontent": "The only true wisdom is in knowing you know nothing.\n— Socrates"
  }
]
```

**Adding more quotes:** append entries to the array. Each `messageid` must be unique.

```json
[
  {
    "messageid": 1,
    "messagecontent": "The only true wisdom is in knowing you know nothing.\n— Socrates"
  },
  {
    "messageid": 2,
    "messagecontent": "In the middle of difficulty lies opportunity.\n— Albert Einstein"
  },
  {
    "messageid": 3,
    "messagecontent": "Life is what happens when you're busy making other plans.\n— John Lennon"
  }
]
```

After editing, run `/hourlyquote reload` to load the new quotes.

### wikiquotes_<lang>.json (Downloaded Quotes)

These files are automatically created when you download WikiQuote quotes. Format:

```json
[
  {
    "messageid": 1,
    "messagecontent": "Quote text from WikiQuote\n— Source Name"
  }
]
```

## Quick Start

1. Install the plugin
2. Download quotes for your language:
   ```
   /hourlyquote quotedownload en
   ```
3. Set the language:
   ```
   /hourlyquote lang en
   ```
4. Players will now receive random WikiQuote quotes every hour!

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `hourlyquote.admin` | Access to HourlyQuote commands | op |

## Requirements

- Spigot/Paper server 1.21 or higher
- Java 17+
- Internet connection (for WikiQuote downloads only)

## License

MIT
