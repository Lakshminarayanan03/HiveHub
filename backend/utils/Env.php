<?php
// HiveHub Control System - Environment Variable Loader

class Env {
    private static $variables = [];
    private static $loaded = false;

    /**
     * Load variables from .env file
     */
    public static function load($path = null) {
        if (self::$loaded) return;
        
        if ($path === null) {
            $path = __DIR__ . '/../.env';
        }

        if (!file_exists($path)) {
            return;
        }

        $lines = file($path, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES);
        foreach ($lines as $line) {
            if (strpos(trim($line), '#') === 0) continue;

            list($name, $value) = explode('=', $line, 2);
            $name = trim($name);
            $value = trim($value);
            
            // Remove quotes if present
            if (preg_match('/^"(.*)"$/', $value, $matches) || preg_match("/^'(.*)'$/", $value, $matches)) {
                $value = $matches[1];
            }

            self::$variables[$name] = $value;
            $_ENV[$name] = $value;
            putenv("$name=$value");
        }
        
        self::$loaded = true;
    }

    /**
     * Get an environment variable
     */
    public static function get($name, $default = null) {
        self::load();
        
        if (isset(self::$variables[$name])) {
            return self::$variables[$name];
        }
        
        $envValue = getenv($name);
        if ($envValue !== false) {
            return $envValue;
        }
        
        return $default;
    }
}
?>
