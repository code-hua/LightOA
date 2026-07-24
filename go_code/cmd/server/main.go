package main

import (
	"context"
	"fmt"
	"log"
	"net/http"
	"os"
	"os/signal"
	"syscall"
	"time"

	"gotest/internal/config"
	"gotest/internal/handler"
	"gotest/internal/model"
	"gotest/internal/router"

	"go.uber.org/zap"
	"go.uber.org/zap/zapcore"
	"gorm.io/driver/mysql"
	"github.com/glebarez/sqlite"
	"gorm.io/gorm"
)

func main() {
	if err := config.Init("configs/config.yaml"); err != nil {
		log.Fatalf("init config failed: %v", err)
	}

	logger := initLogger()
	defer logger.Sync()

	db := initDB()
	if err := db.AutoMigrate(
		&model.User{},
		&model.Department{},
		&model.Approval{},
		&model.CalendarEvent{},
		&model.Notification{},
	); err != nil {
		logger.Fatal("migrate failed", zap.Error(err))
	}

	seedData(db)

	handler.InitUserHandler(db)

	r := router.Setup(db, logger)

	addr := fmt.Sprintf(":%d", config.AppConfig.Server.Port)
	srv := &http.Server{
		Addr:    addr,
		Handler: r,
	}

	go func() {
		logger.Info("server starting", zap.String("addr", addr))
		if err := srv.ListenAndServe(); err != nil && err != http.ErrServerClosed {
			logger.Fatal("listen failed", zap.Error(err))
		}
	}()

	quit := make(chan os.Signal, 1)
	signal.Notify(quit, syscall.SIGINT, syscall.SIGTERM)
	<-quit

	logger.Info("shutting down server...")

	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer cancel()

	if err := srv.Shutdown(ctx); err != nil {
		logger.Fatal("server forced to shutdown", zap.Error(err))
	}

	logger.Info("server exited")
}

func initLogger() *zap.Logger {
	level := zapcore.InfoLevel
	if config.AppConfig.Log.Level == "debug" {
		level = zapcore.DebugLevel
	}

	encoderConfig := zap.NewProductionEncoderConfig()
	encoderConfig.EncodeTime = zapcore.ISO8601TimeEncoder
	encoderConfig.EncodeLevel = zapcore.CapitalLevelEncoder

	var core zapcore.Core
	if config.AppConfig.Log.Output == "stdout" {
		core = zapcore.NewCore(
			zapcore.NewJSONEncoder(encoderConfig),
			zapcore.AddSync(os.Stdout),
			level,
		)
	} else {
		file, err := os.OpenFile(config.AppConfig.Log.Output, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0644)
		if err != nil {
			log.Fatalf("open log file failed: %v", err)
		}
		core = zapcore.NewCore(
			zapcore.NewJSONEncoder(encoderConfig),
			zapcore.AddSync(file),
			level,
		)
	}

	return zap.New(core, zap.AddCaller(), zap.AddStacktrace(zapcore.ErrorLevel))
}

func initDB() *gorm.DB {
	var db *gorm.DB
	var err error

	switch config.AppConfig.Database.Type {
	case "mysql":
		dsn := fmt.Sprintf("%s:%s@tcp(%s:%d)/%s?charset=%s&parseTime=True&loc=Local",
			config.AppConfig.Database.MySQL.User,
			config.AppConfig.Database.MySQL.Password,
			config.AppConfig.Database.MySQL.Host,
			config.AppConfig.Database.MySQL.Port,
			config.AppConfig.Database.MySQL.DBName,
			config.AppConfig.Database.MySQL.Charset)
		db, err = gorm.Open(mysql.Open(dsn), &gorm.Config{})
	default:
		dbPath := config.AppConfig.Database.SQLite.Path
		os.MkdirAll("./data", 0755)
		db, err = gorm.Open(sqlite.Open(dbPath), &gorm.Config{})
	}

	if err != nil {
		log.Fatalf("connect database failed: %v", err)
	}

	sqlDB, err := db.DB()
	if err != nil {
		log.Fatalf("get db instance failed: %v", err)
	}

	sqlDB.SetMaxIdleConns(10)
	sqlDB.SetMaxOpenConns(100)
	sqlDB.SetConnMaxLifetime(time.Hour)

	return db
}

func seedData(db *gorm.DB) {
	var count int64
	db.Model(&model.User{}).Count(&count)
	if count > 0 {
		return
	}

	departments := []model.Department{
		{Name: "总经办", ParentID: nil, ManagerID: uintPtr(1)},
		{Name: "技术部", ParentID: uintPtr(1), ManagerID: uintPtr(2)},
		{Name: "市场部", ParentID: uintPtr(1), ManagerID: uintPtr(5)},
		{Name: "人事部", ParentID: uintPtr(1), ManagerID: nil},
	}
	db.Create(&departments)

	users := []model.User{
		{Username: "admin", Password: "0192023a7bbd73250516f069df18b500", Name: "管理员", Email: "admin@lightoa.com", Phone: "13800000001", DepartmentID: uintPtr(1), Position: "系统管理员", Role: "admin"},
		{Username: "zhangsan", Password: "e10adc3949ba59abbe56e057f20f883e", Name: "张三", Email: "zhangsan@lightoa.com", Phone: "13800000002", DepartmentID: uintPtr(2), Position: "技术主管", Role: "manager"},
		{Username: "lisi", Password: "e10adc3949ba59abbe56e057f20f883e", Name: "李四", Email: "lisi@lightoa.com", Phone: "13800000003", DepartmentID: uintPtr(2), Position: "前端工程师", Role: "employee"},
		{Username: "wangwu", Password: "e10adc3949ba59abbe56e057f20f883e", Name: "王五", Email: "wangwu@lightoa.com", Phone: "13800000004", DepartmentID: uintPtr(3), Position: "市场专员", Role: "employee"},
		{Username: "zhaoliu", Password: "e10adc3949ba59abbe56e057f20f883e", Name: "赵六", Email: "zhaoliu@lightoa.com", Phone: "13800000005", DepartmentID: uintPtr(3), Position: "市场经理", Role: "manager"},
		{Username: "sunqi", Password: "e10adc3949ba59abbe56e057f20f883e", Name: "孙七", Email: "sunqi@lightoa.com", Phone: "13800000006", DepartmentID: uintPtr(4), Position: "人事专员", Role: "employee"},
	}
	db.Create(&users)
}

func uintPtr(n uint) *uint {
	return &n
}
