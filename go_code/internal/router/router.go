package router

import (
	"os"

	"gotest/docs"
	"gotest/internal/handler"
	"gotest/internal/middleware"
	"gotest/internal/repository"
	"gotest/internal/service"

	"github.com/gin-gonic/gin"
	swaggerFiles "github.com/swaggo/files"
	ginSwagger "github.com/swaggo/gin-swagger"
	"go.uber.org/zap"
	"golang.org/x/time/rate"
	"gorm.io/gorm"
)

func Setup(db *gorm.DB, logger *zap.Logger) *gin.Engine {
	docs.SwaggerInfo.BasePath = "/api"

	r := gin.New()

	r.Use(middleware.Recovery(logger))
	r.Use(middleware.Logger(logger))
	r.Use(middleware.CORS())
	r.Use(middleware.ErrorHandler())

	rl := middleware.NewRateLimiter(rate.Limit(100), 200)
	r.Use(rl.Limit())

	r.Use(func(c *gin.Context) {
		c.Set("db", db)
		c.Next()
	})

	userRepo := repository.NewUserRepository(db)
	deptRepo := repository.NewDepartmentRepository(db)
	approvalRepo := repository.NewApprovalRepository(db)
	calendarRepo := repository.NewCalendarRepository(db)
	notifRepo := repository.NewNotificationRepository(db)

	authService := service.NewAuthService(userRepo)
	deptService := service.NewDepartmentService(deptRepo)
	approvalService := service.NewApprovalService(approvalRepo)
	calendarService := service.NewCalendarService(calendarRepo)
	notifService := service.NewNotificationService(notifRepo)

	authHandler := handler.NewAuthHandler(authService)
	deptHandler := handler.NewDepartmentHandler(deptService)
	approvalHandler := handler.NewApprovalHandler(approvalService)
	calendarHandler := handler.NewCalendarHandler(calendarService)
	notifHandler := handler.NewNotificationHandler(notifService)

	r.Static("/uploads", "./uploads")

	r.NoRoute(func(c *gin.Context) {
		path := c.Request.URL.Path
		filePath := "./static" + path
		if info, err := os.Stat(filePath); err == nil && !info.IsDir() {
			c.File(filePath)
			return
		}
		c.File("./static/index.html")
	})

	r.GET("/swagger/*any", ginSwagger.WrapHandler(swaggerFiles.Handler))

	auth := r.Group("/auth")
	{
		auth.POST("/login", authHandler.Login)
		auth.GET("/user/info", middleware.Auth(), authHandler.GetUserInfo)
		auth.POST("/user/logout", middleware.Auth(), authHandler.Logout)
	}

	api := r.Group("/api")
	{
		api.GET("/user/list", handler.ListUsers)
		api.GET("/department/list", deptHandler.ListDepartments)
	}

	authRequired := api.Group("")
	authRequired.Use(middleware.Auth())
	{
		authRequired.GET("/approval/list", approvalHandler.ListApprovals)
		authRequired.POST("/approval/create", approvalHandler.CreateApproval)
		authRequired.POST("/approval/approve", approvalHandler.ApproveApproval)

		authRequired.GET("/calendar/list", calendarHandler.ListEvents)
		authRequired.POST("/calendar/create", calendarHandler.CreateEvent)
		authRequired.POST("/calendar/delete", calendarHandler.DeleteEvent)

		authRequired.GET("/notification/list", notifHandler.ListNotifications)
		authRequired.POST("/notification/read", notifHandler.MarkAsRead)
		authRequired.POST("/notification/create", notifHandler.CreateNotification)
	}

	return r
}
