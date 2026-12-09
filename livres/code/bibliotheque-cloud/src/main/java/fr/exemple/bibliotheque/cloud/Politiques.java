package fr.exemple.bibliotheque.cloud;

/** Les documents de politique, ecrits une fois et verifiables. */
public final class Politiques {

    public static String confianceLambda() {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"Service": "lambda.amazonaws.com"},
                      "Action": "sts:AssumeRole"
                    }
                  ]
                }
                """;
    }

    public static String roleLambda() {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Action": ["logs:CreateLogStream", "logs:PutLogEvents"],
                      "Resource": "arn:aws:logs:eu-west-3:000000000000:log-group:/aws/lambda/bibliotheque-retours:*"
                    },
                    {
                      "Effect": "Allow",
                      "Action": ["dynamodb:UpdateItem", "dynamodb:GetItem"],
                      "Resource": "arn:aws:dynamodb:eu-west-3:000000000000:table/bibliotheque_emprunts"
                    },
                    {
                      "Effect": "Allow",
                      "Action": "s3:GetObject",
                      "Resource": "arn:aws:s3:::bibliotheque-cloud/retours/*"
                    }
                  ]
                }
                """;
    }

    public static String utilisateurPublication() {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Action": "s3:PutObject",
                      "Resource": "arn:aws:s3:::bibliotheque-cloud/exports/*"
                    },
                    {
                      "Effect": "Deny",
                      "Action": "s3:DeleteObject",
                      "Resource": "arn:aws:s3:::bibliotheque-cloud/*"
                    }
                  ]
                }
                """;
    }

    private Politiques() {
    }
}
