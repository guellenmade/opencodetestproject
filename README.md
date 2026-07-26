# Atention! This is a 100% Vibecoded project.
I was bored and decided to try opencode.

# HourlyQuote

A Spigot plugin that sends a random quote to each online player every hour. Every player receives a different quote that only they can see.

## Features

- Sends a random quote to each online player every hour
- Each player receives a different quote (individual messages)
- Customizable quotes via a simple text file
- Automatic setup: creates the quotes folder and default file on first run
- Supports Spigot API 1.21+

## How It Works

1. On first startup, the plugin creates a `plugins/HourlyQuote/quotes.txt` file
2. Add your quotes to this file (one quote per line)
3. Every hour, each online player receives a random quote from the list
4. Each player sees a different quote - messages are private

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
   target/HourlyQuote-1.0.0.jar
   ```

## Installation

1. Download or build `HourlyQuote-1.0.0.jar`

2. Copy the JAR file to your Spigot server's `plugins/` folder:
   ```
   your-server/
   └── plugins/
       └── HourlyQuote-1.0.0.jar
   ```

3. Restart your server or run the reload command:
   ```
   /reload
   ```

4. On first startup, the plugin creates:
   ```
   plugins/
   └── HourlyQuote/
       └── quotes.txt
   ```

5. Edit `plugins/HourlyQuote/quotes.txt` and add your quotes (one per line):
   ```
   The only way to do great work is to love what you do. - Steve Jobs
   In the middle of difficulty lies opportunity. - Albert Einstein
   Life is what happens when you're busy making other plans. - John Lennon
   ```

6. Reload the plugin to load the new quotes:
   ```
   /reload
   ```

## Configuration

Quotes are stored in `plugins/HourlyQuote/quotes.txt`. Each line is treated as one quote. Empty lines are ignored.

## Requirements

- Spigot/Paper server 1.21 or higher
- Java 17+

## License

MIT
