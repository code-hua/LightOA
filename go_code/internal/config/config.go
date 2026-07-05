package config

import (
	"fmt"

	"github.com/spf13/viper"
)

type Config struct {
	Server    ServerConfig    `mapstructure:"server"`
	Database  DatabaseConfig  `mapstructure:"database"`
	JWT       JWTConfig       `mapstructure:"jwt"`
	RateLimit RateLimitConfig `mapstructure:"ratelimit"`
	Upload    UploadConfig    `mapstructure:"upload"`
	Log       LogConfig       `mapstructure:"log"`
}

type ServerConfig struct {
	Port int    `mapstructure:"port"`
	Mode string `mapstructure:"mode"`
}

type DatabaseConfig struct {
	Host     string `mapstructure:"host"`
	Port     int    `mapstructure:"port"`
	User     string `mapstructure:"user"`
	Password string `mapstructure:"password"`
	DBName   string `mapstructure:"dbname"`
	Charset  string `mapstructure:"charset"`
}

type JWTConfig struct {
	Secret string `mapstructure:"secret"`
	Expire int    `mapstructure:"expire"`
}

type RateLimitConfig struct {
	Rate  int `mapstructure:"rate"`
	Burst int `mapstructure:"burst"`
}

type UploadConfig struct {
	MaxSize  int    `mapstructure:"max_size"`
	SavePath string `mapstructure:"save_path"`
}

type LogConfig struct {
	Level  string `mapstructure:"level"`
	Output string `mapstructure:"output"`
}

var AppConfig Config

func Init(configPath string) error {
	viper.SetConfigFile(configPath)
	if err := viper.ReadInConfig(); err != nil {
		return err
	}

	viper.BindEnv("database.host", "GOTEST_DB_HOST")
	viper.BindEnv("database.port", "GOTEST_DB_PORT")
	viper.BindEnv("database.user", "GOTEST_DB_USER")
	viper.BindEnv("database.password", "GOTEST_DB_PASSWORD")
	viper.BindEnv("database.dbname", "GOTEST_DB_NAME")
	viper.BindEnv("jwt.secret", "GOTEST_JWT_SECRET")
	viper.BindEnv("server.port", "GOTEST_SERVER_PORT")

	if err := viper.Unmarshal(&AppConfig); err != nil {
		return err
	}
	return nil
}

func (d *DatabaseConfig) DSN() string {
	return fmt.Sprintf("%s:%s@tcp(%s:%d)/%s?charset=%s&parseTime=True&loc=Local",
		d.User, d.Password, d.Host, d.Port, d.DBName, d.Charset)
}
