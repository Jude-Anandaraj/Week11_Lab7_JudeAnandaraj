module campus.atm {
	requires javafx.controls;
	requires java.sql;

	opens application to javafx.graphics;
	opens ca.campusbank.atm.model to javafx.base;
}
