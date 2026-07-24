APP_NAME := gocode
BUILD_DIR := build

.PHONY: build build-linux build-windows run clean test swagger

build:
	CGO_ENABLED=0 go build -ldflags="-s -w" -o $(BUILD_DIR)/$(APP_NAME) cmd/server/main.go
	cp -r configs $(BUILD_DIR)/
	cp -r static $(BUILD_DIR)/
	cp -r data $(BUILD_DIR)/

build-linux:
	CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -ldflags="-s -w" -o $(BUILD_DIR)/$(APP_NAME)-linux cmd/server/main.go

build-windows:
	CGO_ENABLED=0 GOOS=windows GOARCH=amd64 go build -ldflags="-s -w" -o $(BUILD_DIR)/$(APP_NAME).exe cmd/server/main.go
	cp -r configs $(BUILD_DIR)/
	cp -r static $(BUILD_DIR)/
	cp -r data $(BUILD_DIR)/

run:
	cd $(BUILD_DIR) && ./$(APP_NAME)

clean:
	rm -rf $(BUILD_DIR)

test:
	go test -v ./...

swagger:
	swag init -g cmd/server/main.go -o docs
